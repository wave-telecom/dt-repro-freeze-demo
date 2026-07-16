rootProject.name = "dt-repro"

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
    // The Dynatrace Android Gradle plugin ships on Maven Central only under the legacy
    // classpath coordinate (no plugin-marker artifact), so map the plugin id to it.
    resolutionStrategy {
        eachPlugin {
            if (requested.id.id.startsWith("com.dynatrace.instrumentation")) {
                useModule("com.dynatrace.tools.android:gradle-plugin:${requested.version}")
            }
        }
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

include(":composeApp")
