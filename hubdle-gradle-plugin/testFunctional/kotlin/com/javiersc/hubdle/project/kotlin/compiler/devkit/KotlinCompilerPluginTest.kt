package com.javiersc.hubdle.project.kotlin.compiler.devkit

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldMatch
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import org.junit.jupiter.api.Test

internal class KotlinCompilerPluginTest : GradleTestKitTest() {

    @Test
    fun `DevKit compiler plugin and Gradle plugin are tested and published`() {
        gradleTestKitTest(SANDBOX_PATH) {
            val compilerDir: File = projectDir.resolve("example-compiler")
            val repository: File = projectDir.resolve("build/m2")

            val output: String =
                gradlew(
                        "allTests",
                        ":example-gradle-plugin:allVersionedFunctionalTests",
                        "publishToMavenLocal",
                        "-Dmaven.repo.local=$repository",
                        "--no-scan",
                    )
                    .output
            output.shouldContain("BUILD SUCCESSFUL")

            compilerDir
                .resolve("common/test/data/box")
                .fileNames()
                .shouldContainExactlyInAnyOrder("simple.fir.txt", "simple.ir.txt", "simple.kt")

            compilerDir
                .resolve("build/test-gen")
                .walkTopDown()
                .filter { file: File -> file.name == "JvmBoxTestGenerated.java" }
                .map(File::readText)
                .filter { text: String ->
                    text.contains("""@TestMetadata("example-compiler/common/test/data/box")""")
                }
                .filter { text: String -> text.contains("public void testSimple()") }
                .toList()
                .shouldNotBeEmpty()

            output.shouldContain("Task :example-compiler:installForFunctionalTest")
            output.shouldMatch(
                Regex("""(?s).*Task :example-gradle-plugin:k\d\w*FunctionalTest.*""")
            )
            projectDir
                .resolve("example-gradle-plugin/build/test-results")
                .walkTopDown()
                .filter { file: File ->
                    file.name == "TEST-com.kotlin.devkit.ExampleFunctionalTest.xml"
                }
                .toList()
                .shouldNotBeEmpty()

            val groupDir: File = repository.resolve("com/kotlin/devkit")

            val rootDir: File = groupDir.resolve("example-compiler/1.2.3")
            rootDir.resolve("example-compiler-1.2.3.module").shouldBeAFile()
            rootDir.resolve("example-compiler-1.2.3.pom").shouldBeAFile()

            val targetDirs: List<File> =
                groupDir.listFiles().orEmpty().filter { file: File ->
                    file.name.startsWith("example-compiler-k")
                }
            targetDirs.shouldHaveSize(1)
            val target: String = targetDirs.single().name
            val targetDir: File = targetDirs.single().resolve("1.2.3")
            targetDir.resolve("$target-1.2.3.module").shouldBeAFile()
            targetDir.resolve("$target-1.2.3-sources.jar").shouldBeAFile()

            val pom: String = targetDir.resolve("$target-1.2.3.pom").readText()
            pom.shouldContain("<name>Sandbox name</name>")
            pom.shouldNotContain("<dependencies>")

            ZipFile(targetDir.resolve("$target-1.2.3.jar")).use { jar: ZipFile ->
                val entries: List<String> = jar.entries().toList().map(ZipEntry::getName)
                val manifest: String =
                    jar.getInputStream(jar.getEntry("META-INF/MANIFEST.MF")).reader().readText()

                manifest.shouldContain("Kotlin-Compiler-Plugin-Multi-Release: true")
                entries.shouldContain(
                    "META-INF/services/org.jetbrains.kotlin.compiler.plugin.CompilerPluginRegistrar"
                )
                entries.shouldContain(
                    "META-INF/services/org.jetbrains.kotlin.compiler.plugin.CommandLineProcessor"
                )
                entries
                    .filter { entry: String ->
                        entry.startsWith("META-INF/kotlin/plugin/com.kotlin.devkit/versions/")
                    }
                    .filter { entry: String ->
                        entry.endsWith("/com/kotlin/devkit/DevKitPluginRegistrar.class")
                    }
                    .shouldNotBeEmpty()
                entries
                    .filter { entry: String -> entry.startsWith("com/kotlin/devkit/DevKitPlugin") }
                    .shouldBeEmpty()
            }
        }
    }
}

private fun File.fileNames(): List<String> =
    walkTopDown().filter(File::isFile).map(File::getName).toList()

private const val SANDBOX_PATH: String = "kotlin/compiler/devkit/compiler-plugin"
