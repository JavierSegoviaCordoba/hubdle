@file:Suppress("PackageDirectoryMismatch")

hubdle {
    config {
        publishing {
            mavenCentral { //
                isEnabled.set(false)
            }
        }
        versioning { //
            calver()
        }
    }

    gradle {
        versionCatalogs {
            catalog { //
                library("sandbox-library", "com.kotlin.jvm:library:1.0.0")
            }
        }
    }
}
