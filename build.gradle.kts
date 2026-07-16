plugins {
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    id("com.dynatrace.instrumentation") version "8.341.1.1004"
}

dynatrace {
    configurations {
        create("Default") {
            autoStart {
                applicationId("dtrepro")
                beaconUrl("https://dummy.live.dynatrace.com/mbeacon")
            }
            // Test (this time with build cache OFF): disable the COMPOSE user-interaction
            // instrumentation. calculateTouchInformation lives in
            // com.dynatrace.agent.compose.userinteraction, which this flag gates — the
            // classic userActions.enabled(false) only covers the view-based subsystem.
            // The earlier composeEnabled(false) test was a cached (FROM-CACHE) no-op.
            exclude {
                packages(
                    "androidx.compose.ui.node",
                    //"androidx.compose.ui.input",
                    //"androidx.compose.ui.input.pointer"
                )
            }
        }
    }
}
