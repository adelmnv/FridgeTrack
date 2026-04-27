pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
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

rootProject.name = "FridgeTrack"
include(":app")

include(":feature:products")
include(":feature:recipes")
include(":feature:grocery")
include(":feature:notifications")

include(":core:domain")
include(":core:data")
include(":core:ui")
include(":core:common")
include(":core:testing")