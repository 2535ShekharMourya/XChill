rootProject.name = "XChill"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
    }
}

plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

include(":app")
project(":app").projectDir = file("composeApp")

include(":core:common")
include(":core:designsystem")
include(":core:database")
include(":core:network")
include(":core:domain")
include(":core:data")
include(":core:player")

include(":feature:home")
include(":feature:feed")
include(":feature:search")
include(":feature:profile")
include(":feature:favorite")
include(":feature:settings")
include(":feature:auth")