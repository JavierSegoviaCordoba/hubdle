@file:Suppress("PackageDirectoryMismatch")

import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

plugins { //
    id("com.javiersc.hubdle")
}

version = "1.2.3"

hubdle {
    config {
        publishing()

        versioning { //
            isEnabled.set(false)
        }
    }

    kotlin {
        compilerPlugin {
            ideaVersionsEnabled(false)
            generateTestsClass("com.kotlin.devkit.TestsGeneratorKt")
            versionHierarchy { //
                splitDev(2, 4, 20)
            }
            componentRegistrar("com.kotlin.devkit.DevKitPluginRegistrar")
            commandLineProcessor("com.kotlin.devkit.DevKitPluginCLP")
        }
    }
}

afterEvaluate {
    val kotlin = extensions.getByType<KotlinMultiplatformExtension>()
    for (target in kotlin.targets.sortedBy { it.name }) println("TARGET ${target.name}")
}
