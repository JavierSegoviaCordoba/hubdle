hubdle {
    config {
        publishing {
            mavenCentral { //
                isEnabled.set(false)
            }
        }

        versioning { //
            isEnabled.set(false)
        }
    }

    kotlin {
        compilerPlugin {
            componentRegistrar("com.kotlin.devkit.DevKitPluginRegistrar")
            commandLineProcessor("com.kotlin.devkit.DevKitPluginCLP")
        }
    }
}
