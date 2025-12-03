pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal() // This is critical for finding plugins like KSP
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "My Application"
include(":app")