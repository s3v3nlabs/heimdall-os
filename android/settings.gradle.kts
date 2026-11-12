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
    }
}
rootProject.name = "heimdall-os"
include(":core-ui")
include(":heimdalld-aidl")
include(":blackframe-launcher")
include(":heimdall-companion")
