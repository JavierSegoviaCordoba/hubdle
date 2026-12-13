@file:Suppress("PackageDirectoryMismatch")

plugins {
    id("com.javiersc.hubdle")
}

version = "9.8.3-alpha.4"

hubdle {
    config {
        publishing {
            mavenCentral { //
                isEnabled.set(false)
            }
        }

        versioning {
            isEnabled.set(false)
        }
    }

    kotlin {
        multiplatform {
            jvm()
            linux {
                linuxX64()
            }
        }
    }
}
