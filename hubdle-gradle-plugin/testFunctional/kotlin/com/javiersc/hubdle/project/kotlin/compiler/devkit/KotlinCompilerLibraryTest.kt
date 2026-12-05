package com.javiersc.hubdle.project.kotlin.compiler.devkit

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.Test

internal class KotlinCompilerLibraryTest : GradleTestKitTest() {

    private val basePath = "kotlin/compiler/devkit"

    @Test
    fun `DevKit compiler library compiles the Hubdle main source set`() {
        gradleTestKitTest("$basePath/compiler-library") {
            val output: String = gradlew("assemble", "--no-scan").output
            output.shouldContain("BUILD SUCCESSFUL")
            output.shouldContain("REPOSITORY https://redirector.kotlinlang.org/maven/bootstrap")
            output.shouldContain("REPOSITORY https://redirector.kotlinlang.org/maven/dev/")
            projectDir
                .resolve("build")
                .walkTopDown()
                .filter { it.name == "NamesKt.class" }
                .toList()
                .shouldNotBeEmpty()
        }
    }
}

internal class KotlinCompilerLibraryIdeTest : GradleTestKitTest() {

    @Test
    fun `DevKit compiler library compiles against the IDE compilers`() {
        gradleTestKitTest("kotlin/compiler/devkit/compiler-library-ide") {
            val output: String = gradlew("assemble", "--no-scan").output
            output.shouldContain("BUILD SUCCESSFUL")

            // IntelliJ IDEA 2026.3 targets, for example `k250_ij263_18`
            val ideTargets: List<String> =
                output
                    .lines()
                    .map(String::trim)
                    .filter { it.startsWith("TARGET ") }
                    .map { it.removePrefix("TARGET ") }
                    .filter { IdeTargetRegex.matches(it) }
            ideTargets.shouldNotBeEmpty()
            for (target in ideTargets) {
                val task = "compileKotlin${target.replaceFirstChar(Char::uppercaseChar)}"
                output.shouldContain("Task :$task")
            }
        }
    }
}

private val IdeTargetRegex = Regex("""^k\d+_ij263_\d+$""")
