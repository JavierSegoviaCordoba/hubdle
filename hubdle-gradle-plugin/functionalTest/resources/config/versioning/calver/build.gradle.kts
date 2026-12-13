@file:Suppress("PackageDirectoryMismatch")

plugins {
    id("com.javiersc.hubdle")
    `java-library`
}

hubdle {
    config {
        versioning {
            calver {
                tagPrefix.set("v")
            }
        }
    }
}
