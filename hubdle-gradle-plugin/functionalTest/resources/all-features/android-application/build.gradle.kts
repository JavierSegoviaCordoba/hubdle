@file:Suppress("PackageDirectoryMismatch")

hubdle {
    kotlin {
        android {
            application {
                features { //
                    compose()
                }

                main {
                    dependencies { //
                        implementation(project(":android-library"))
                    }
                }
            }
        }
    }
}
