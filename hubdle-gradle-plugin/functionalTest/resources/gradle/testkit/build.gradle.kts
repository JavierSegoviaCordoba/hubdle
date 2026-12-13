@file:Suppress("PackageDirectoryMismatch")

plugins { //
    id("com.javiersc.hubdle")
}

// Not a semantic version, as the ones of the commits after a tag, or with uncommitted changes
allprojects { //
    version = "1.2.3.4+abc"
}

hubdle {
    config {
        versioning { //
            isEnabled.set(false)
        }
    }
}
