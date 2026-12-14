@file:Suppress("PackageDirectoryMismatch")

hubdle {
    config {
        explicitApi()
        format { //
            isEnabled.set(false)
        }
        versioning { //
            isEnabled.set(false)
        }
    }

    kotlin {
        android {
            library {
                features {
                    compose()
                    coroutines()
                }

                main {
                    dependencies { //
                        implementation(hubdle.androidx.compose.foundation)
                    }
                }
            }
        }
    }
}
