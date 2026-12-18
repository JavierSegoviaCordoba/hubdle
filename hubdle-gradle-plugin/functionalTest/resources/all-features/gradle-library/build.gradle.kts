@file:Suppress("PackageDirectoryMismatch")

hubdle {
    config {
        publishing {
            mavenCentral { //
                isEnabled.set(false)
            }
        }
    }

    gradle { //
        library()
    }

    kotlin { //
        jvm()
    }
}
