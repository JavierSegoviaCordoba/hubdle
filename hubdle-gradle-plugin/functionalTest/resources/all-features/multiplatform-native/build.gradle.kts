@file:Suppress("PackageDirectoryMismatch")

hubdle {
    config { //
        explicitApi()
    }

    kotlin {
        multiplatform {
            features {
                atomicfu()
                coroutines()
                // Only the targets of the current OS, so only one Kotlin/Native target is built
                minimumTargetPerOs()
                serialization()
            }

            // `native { allEnabled() }` doesn't enable any target, as it only sets `allEnabled` in
            // the target groups without enabling them, so each group is enabled here
            native()
            androidNative { //
                androidNativeArm64()
            }
            apple {
                ios { //
                    iosArm64()
                }
                macos { //
                    macosArm64()
                }
                tvos { //
                    tvosArm64()
                }
                watchos { //
                    watchosArm64()
                }
            }
            linux { //
                linuxX64()
            }
            mingw { //
                mingwX64()
            }
            wasm { //
                wasi()
            }
        }
    }
}
