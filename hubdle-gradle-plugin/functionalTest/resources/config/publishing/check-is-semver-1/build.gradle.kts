@file:Suppress("PackageDirectoryMismatch")

plugins {
    id("com.javiersc.hubdle")
}

version = "1.0.0.1+abc"

hubdle {
    config {
        publishing {
            maven {
                repositories { //
                    mavenLocalTest()
                }
            }
        }

        versioning {
            isEnabled.set(false)
        }
    }

    kotlin {
        jvm()
    }
}
