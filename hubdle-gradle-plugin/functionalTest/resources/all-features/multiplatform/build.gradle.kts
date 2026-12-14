@file:Suppress("PackageDirectoryMismatch")

hubdle {
    config {
        binaryCompatibilityValidator()
        explicitApi()
        publishing {
            mavenCentral { //
                isEnabled.set(false)
            }
        }
    }

    kotlin {
        multiplatform {
            features {
                buildkonfig {
                    buildkonfig {
                        packageName = "com.kotlin.jvm.sandbox.project.multiplatform"
                        defaultConfigs {}
                    }
                }
                compose()
                coroutines()
                kopy()
                kotest()
                molecule()
                serialization()
            }

            common()
            android {
                // The AndroidX libraries of Compose need at least 36, and Hubdle's default is 35
                compileSdk.set(36)
            }
            apple {
                ios {
                    iosArm64()
                    iosSimulatorArm64()
                }
                macos { //
                    macosArm64()
                }
            }
            js()
            jvm()
            jvmAndAndroid()
            wasm { //
                js()
            }
        }
    }
}
