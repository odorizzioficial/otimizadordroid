package com.otimizadordroid.shizuku

import java.io.BufferedReader
import java.io.InputStreamReader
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

    override fun destroy() {
        exitProcess(0)
    }
}
