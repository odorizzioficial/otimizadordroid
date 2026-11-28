// IUserService.aidl
package com.otimizadordroid.shizuku;

// This interface runs INSIDE the privileged Shizuku process (shell/system UID),
// never inside our normal app process. Shizuku binds it for us via
// Shizuku.bindUserService(), which is how we gain access to protected
// operations (running `pm compile`, `pm list packages`, etc.) without root.
interface IUserService {

    // Executes a single shell command with the privileges granted by Shizuku
    // (ADB shell, or higher if the user has rooted + granted Shizuku root)
    // and returns combined stdout/stderr.
    String execCommand(String command);

    // Convenience helper specifically for ART compilation, mirrors:
    //   pm compile -m <mode> -f <packageName>
    // mode is one of: "speed", "speed-profile", "verify"
    String compilePackage(String packageName, String mode);

    // Removes a package for one user by calling the PackageManager binder directly
    // (the same call Canta makes), NOT the `pm uninstall` shell front-end - Android 17
    // made that front-end refuse system apps for non-root callers. Returns "Success"
    // or a "Failure [...]"/"ERROR: ..." message.
    String uninstallPackage(String packageName, int userId, boolean keepData);

    // Removes the Recents cards (tasks) of the given packages (comma separated) through
    // the ActivityTaskManager binder. Returns "OK <n>" or "ERROR: ...".
    String removeRecentTasks(String packagesCsv);

    // Lets the host app terminate the remote process when it's done.
    void destroy();
}
