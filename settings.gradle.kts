pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // Shizuku artifacts are published on Maven Central under the rikka.shizuku group,
        // no extra repo needed, kept here for clarity / future custom mirrors.
    }
}

rootProject.name = "OtimizadorDroid"
include(":app")
