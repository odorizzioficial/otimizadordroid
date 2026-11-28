package com.otimizadordroid.shizuku

import android.content.ComponentName
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.os.Parcel
import java.io.BufferedReader
import java.io.InputStreamReader
import java.lang.reflect.InvocationHandler
import java.lang.reflect.InvocationTargetException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.system.exitProcess

/**
 * Runs OUTSIDE our normal app process. Shizuku forks/binds this class inside its own
 * privileged process (adb shell UID, or root if the user granted Shizuku root),
 * which is what lets OtimizadorDroid run `pm compile` and similar system commands
 * without ever requesting root itself.
 *
 * This class must have a no-arg or (Context) constructor and is instantiated
 * reflectively by Shizuku's server - do not add other constructors.
 */
class UserService : IUserService.Stub() {

    override fun execCommand(command: String): String {
        return try {
            val process = ProcessBuilder("sh", "-c", command)
                .redirectErrorStream(true)
                .start()
            val output = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
            process.waitFor()
            output
        } catch (t: Throwable) {
            "ERROR: ${t.message}"
        }
    }

    override fun compilePackage(packageName: String, mode: String): String {
        // -f forces recompilation even if the package already has up-to-date OAT/ART files.
        val safeMode = if (mode == "speed" || mode == "speed-profile" || mode == "verify") mode else "speed-profile"
        return execCommand("pm compile -m $safeMode -f $packageName")
    }

    /**
     * Calls IPackageManager.deletePackageVersioned straight through the system binder
     * (this process runs as the shell uid via Shizuku, with no hidden-API restrictions),
     * skipping the `pm` shell front-end whose Android 17 guard says "only root can delete
     * system app for a particular user". DELETE_SYSTEM_APP (0x4) is what makes a
     * single-user removal of a system app valid; DELETE_KEEP_DATA (0x1) keeps its data.
     * The result comes back through a hand-rolled observer Binder; if that callback never
     * arrives (or its format differs on some ROM) we fall back to checking whether the
     * package is still listed for the user.
     */
    override fun uninstallPackage(packageName: String, userId: Int, keepData: Boolean): String {
        return try {
            val serviceManager = Class.forName("android.os.ServiceManager")
            val pmBinder = serviceManager.getMethod("getService", String::class.java).invoke(null, "package") as IBinder
            val ipmStub = Class.forName("android.content.pm.IPackageManager\$Stub")
            val ipm = ipmStub.getMethod("asInterface", IBinder::class.java).invoke(null, pmBinder)
            val ipmInterface = Class.forName("android.content.pm.IPackageManager")
            val observerClass = Class.forName("android.content.pm.IPackageDeleteObserver2")
            val descriptor = "android.content.pm.IPackageDeleteObserver2"

            val latch = CountDownLatch(1)
            var resultCode = Int.MIN_VALUE
            var resultMessage: String? = null
            val observerBinder = object : Binder() {
                override fun onTransact(code: Int, data: Parcel, reply: Parcel?, flags: Int): Boolean {
                    return try {
                        data.enforceInterface(descriptor)
                        // 1 = onUserActionRequired(Intent), 2 = onPackageDeleted(pkg, code, msg)
                        if (code == 2) {
                            data.readString()
                            resultCode = data.readInt()
                            resultMessage = data.readString()
                            latch.countDown()
                        }
                        true
                    } catch (t: Throwable) {
                        false
                    }
                }
            }
            val observer = java.lang.reflect.Proxy.newProxyInstance(
                ClassLoader.getSystemClassLoader(),
                arrayOf(observerClass),
                InvocationHandler { _, method, _ ->
                    when (method.name) {
                        "asBinder" -> observerBinder
                        "hashCode" -> System.identityHashCode(observerBinder)
                        "equals" -> false
                        "toString" -> "PackageDeleteObserver"
                        else -> null
                    }
                }
            )

            val versionedClass = Class.forName("android.content.pm.VersionedPackage")
            val versioned = versionedClass.getConstructor(String::class.java, Int::class.javaPrimitiveType)
                .newInstance(packageName, -1) // -1 = VERSION_CODE_HIGHEST
            val flags = 0x4 or (if (keepData) 0x1 else 0)
            val method = ipmInterface.methods.first { it.name == "deletePackageVersioned" && it.parameterTypes.size == 4 }
            method.invoke(ipm, versioned, observer, userId, flags)

            latch.await(15, TimeUnit.SECONDS)
            when {
                resultCode == 1 -> "Success"
                resultCode != Int.MIN_VALUE -> "Failure [code $resultCode${resultMessage?.let { ": $it" } ?: ""}]"
                !stillInstalled(packageName, userId) -> "Success"
                else -> "Failure [no answer from PackageManager]"
            }
        } catch (e: InvocationTargetException) {
            val cause = e.targetException ?: e
            "ERROR: ${cause.javaClass.simpleName}: ${cause.message ?: "sem detalhes"}"
        } catch (t: Throwable) {
            "ERROR: ${t.javaClass.simpleName}: ${t.message ?: "sem detalhes"}"
        }
    }

    private fun stillInstalled(packageName: String, userId: Int): Boolean =
        execCommand("pm list packages --user $userId $packageName")
            .lineSequence().any { it.trim() == "package:$packageName" }

    /** Tira da tela de Recentes os cards dos pacotes informados (IActivityTaskManager.removeTask). */
    override fun removeRecentTasks(packagesCsv: String): String {
        return try {
            val pkgs = packagesCsv.split(',').filter { it.isNotBlank() }.toSet()
            val sm = Class.forName("android.os.ServiceManager")
            val binder = sm.getMethod("getService", String::class.java).invoke(null, "activity_task") as IBinder
            val atm = Class.forName("android.app.IActivityTaskManager\$Stub")
                .getMethod("asInterface", IBinder::class.java).invoke(null, binder)
            val atmClass = Class.forName("android.app.IActivityTaskManager")
            val getRecent = atmClass.methods.first { it.name == "getRecentTasks" && it.parameterTypes.size == 3 }
            // 3 = RECENT_WITH_EXCLUDED | RECENT_IGNORE_UNAVAILABLE
            val slice = getRecent.invoke(atm, 100, 3, 0)
            val list = slice!!.javaClass.getMethod("getList").invoke(slice) as List<*>
            val remove = atmClass.methods.first { it.name == "removeTask" && it.parameterTypes.size == 1 }
            var n = 0
            for (t in list) {
                if (t == null) continue
                val c = t.javaClass
                val taskId = c.getField("taskId").getInt(t)
                val comp = (runCatching { c.getField("baseIntent").get(t) as? Intent }.getOrNull())?.component
                    ?: runCatching { c.getField("origActivity").get(t) as? ComponentName }.getOrNull()
                    ?: runCatching { c.getField("realActivity").get(t) as? ComponentName }.getOrNull()
                if (comp != null && comp.packageName in pkgs) {
                    if (remove.invoke(atm, taskId) == true) n++
                }
            }
            "OK $n"
        } catch (e: InvocationTargetException) {
            val cause = e.targetException ?: e
            "ERROR: ${cause.javaClass.simpleName}: ${cause.message ?: "sem detalhes"}"
        } catch (t: Throwable) {
            "ERROR: ${t.javaClass.simpleName}: ${t.message ?: "sem detalhes"}"
        }
    }

    override fun destroy() {
        exitProcess(0)
    }
}
