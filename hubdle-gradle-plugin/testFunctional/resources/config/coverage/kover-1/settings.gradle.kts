@file:Suppress("PackageDirectoryMismatch")

plugins { //
    id("com.javiersc.hubdle")
}

hubdleSettings {
    coverage {
        kover {
            reports {
                excludedClasses.add("com.kotlin.jvm.sandbox.project.library.*")
            }
        }
    }
}

dependencyResolutionManagement {
    repositories { //
        mavenLocalTest()
    }
}
