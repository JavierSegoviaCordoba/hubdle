@file:Suppress("PackageDirectoryMismatch")

plugins {
    id("com.javiersc.hubdle")
}

hubdle {
    config {
        format { enabled(false) }

        versioning {
            isEnabled.set(false)
        }
    }

    kotlin {
        multiplatform {
            features {
                roborazzi()
                jvmVersion(JavaVersion.VERSION_17)
            }

            jvm()
        }
    }
}
