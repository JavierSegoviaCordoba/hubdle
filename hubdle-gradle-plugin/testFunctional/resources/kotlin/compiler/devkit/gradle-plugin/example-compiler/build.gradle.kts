hubdle {
    kotlin {
        compilerPlugin {
            componentRegistrar("com.kotlin.devkit.DevKitPluginRegistrar")
            commandLineProcessor("com.kotlin.devkit.DevKitPluginCLP")
        }
    }
}
