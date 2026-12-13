@file:Suppress("PackageDirectoryMismatch")

import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

plugins { //
    id("com.javiersc.hubdle")
}

hubdle {
    config {
        versioning { //
            isEnabled.set(false)
        }
    }

    kotlin {
        compilerLibrary {
            // Only IntelliJ IDEA 2026.3, so a new IDE never changes the tests
            ideaVersions(min = "263", max = 263)
        }
    }
}

afterEvaluate {
    val kotlin = extensions.getByType<KotlinMultiplatformExtension>()
    for (target in kotlin.targets.sortedBy { it.name }) println("TARGET ${target.name}")
}
