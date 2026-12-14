@file:Suppress("PackageDirectoryMismatch")

plugins { //
    id("com.javiersc.hubdle")
}

hubdleSettings {
    autoInclude()
    buildScan { //
        publishAlways.set(false)
    }
    catalog()
    coverage()
}
