@file:Suppress("PackageDirectoryMismatch")

hubdle {
    config { //
        explicitApi()
    }

    kotlin {
        android {
            library {
                features {
                    compose()
                    coroutines()
                }
            }
        }
    }
}
