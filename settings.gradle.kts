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

rootProject.name = "GymTracker"

// [START:TASK-024] Clean 11-module architecture registration
include(":app")
include(":core:model")
include(":core:database")
include(":core:data")
include(":core:ui")
include(":feature:onboarding")
include(":feature:templates")
include(":feature:exercises")
include(":feature:workout")
include(":feature:analytics")
include(":feature:coach")
// [END:TASK-024]
