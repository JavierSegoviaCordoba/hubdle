package com.javiersc.hubdle.project.kotlin.compiler.devkit

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.kotlin.compiler.devkit.DeleteCompilerTextTestFiles
import hubdle
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import java.io.File
import kotlin.test.Test
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.the
import org.jetbrains.kotlin.compiler.plugin.devkit.DevKitCompilerConfigExtension

internal class KotlinCompilerPluginTest : GradleProjectTest() {

    @Test
    fun `deleteCompilerTextTestFiles deletes the dumps of every DevKit test source set`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            val commonDumpsDir: File = projectDir.resolve("common/test/data/dumps")
            val jsDumpsDir: File = projectDir.resolve("js/test/data/dumps")
            val dumps: List<File> =
                listOf(
                    commonDumpsDir.resolve("TODO.fir.txt"),
                    commonDumpsDir.resolve("disabled.fir.ir.txt"),
                    commonDumpsDir.resolve("foo.2420.fir.patch"),
                    commonDumpsDir.resolve("foo.2420.fir.txt"),
                    commonDumpsDir.resolve("foo.fir.txt"),
                    commonDumpsDir.resolve("foo.kt"),
                    jsDumpsDir.resolve("bar.fir.txt"),
                    jsDumpsDir.resolve("bar.kt"),
                )
            for (dump in dumps) {
                dump.parentFile.mkdirs()
                dump.writeText("DUMP")
            }

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin ->
                    kotlin.compilerPlugin { compilerPlugin ->
                        compilerPlugin.componentRegistrar("com.kotlin.devkit.DevKitPluginRegistrar")
                        compilerPlugin.commandLineProcessor("com.kotlin.devkit.DevKitPluginCLP")
                    }
                }
            }

            project.evaluate()

            tasks
                .named<DeleteCompilerTextTestFiles>(DeleteCompilerTextTestFiles.NAME)
                .get()
                .deleteFiles()

            commonDumpsDir
                .fileNames()
                .shouldContainExactlyInAnyOrder("TODO.fir.txt", "disabled.fir.ir.txt", "foo.kt")
            jsDumpsDir.fileNames().shouldContainExactlyInAnyOrder("bar.kt")
        }
    }

    @Test
    fun `plugin ID, class loader ID and generated classes package are set in the DevKit`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin ->
                    kotlin.compilerPlugin { compilerPlugin ->
                        compilerPlugin.pluginId("com.kotlin.devkit.plugin")
                        compilerPlugin.classLoaderId("com.kotlin.devkit.loader")
                        compilerPlugin.generatedClassesPackage("com.kotlin.devkit.generated")
                        compilerPlugin.componentRegistrar("com.kotlin.devkit.DevKitPluginRegistrar")
                        compilerPlugin.commandLineProcessor("com.kotlin.devkit.DevKitPluginCLP")
                    }
                }
            }

            project.evaluate()

            val devKit: DevKitCompilerConfigExtension = the()
            devKit.pluginId.get().shouldBe("com.kotlin.devkit.plugin")
            devKit.classLoaderId.get().shouldBe("com.kotlin.devkit.loader")
            devKit.generatedClassesPackage.get().shouldBe("com.kotlin.devkit.generated")
        }
    }
}

private fun File.fileNames(): List<String> =
    walkTopDown().filter(File::isFile).map(File::getName).toList()

private const val SANDBOX_PATH: String = "kotlin/compiler/devkit/k250"
