@file:Suppress("PackageDirectoryMismatch")

hubdle {
    config {
        format { //
            isEnabled.set(false)
        }
        versioning { //
            isEnabled.set(false)
        }
    }

    kotlin {
        android {
            application {
                features { //
                    compose()
                }

                main {
                    dependencies { //
                        implementation(project(":library"))
                    }
                }
            }
        }
    }
}
