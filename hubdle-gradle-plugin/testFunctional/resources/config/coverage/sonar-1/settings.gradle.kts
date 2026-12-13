@file:Suppress("PackageDirectoryMismatch")

plugins { //
    id("com.javiersc.hubdle")
}

hubdleSettings { //
    coverage()
}

dependencyResolutionManagement {
    repositories { //
        mavenLocalTest()
    }
}
