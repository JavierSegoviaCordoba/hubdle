package com.javiersc.hubdle.project.kotlin.compiler.devkit

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.string.shouldContain
import java.io.File
import org.junit.jupiter.api.Test

internal class KotlinCompilerLibraryTest : GradleTestKitTest() {

    @Test
    fun `DevKit compiler library compiles against the Kotlin and the IDE compilers`() {
        gradleTestKitTest(SANDBOX_PATH) {
            val output: String = gradlew("assemble", "--no-scan").output
            output.shouldContain("BUILD SUCCESSFUL")
            output.shouldContain("REPOSITORY https://redirector.kotlinlang.org/maven/bootstrap")
            output.shouldContain("REPOSITORY https://redirector.kotlinlang.org/maven/dev/")

            projectDir
                .resolve("build")
                .walkTopDown()
                .filter { file: File -> file.name == "NamesKt.class" }
                .toList()
                .shouldNotBeEmpty()

            val ideTargets: List<String> =
                output
                    .lines()
                    .map(String::trim)
                    .filter { line: String -> line.startsWith("TARGET ") }
                    .map { line: String -> line.removePrefix("TARGET ") }
                    .filter { target: String -> IDE_TARGET_REGEX.matches(target) }
            ideTargets.shouldNotBeEmpty()
            for (target in ideTargets) {
                val task: String = "compileKotlin${target.replaceFirstChar(Char::uppercaseChar)}"
                output.shouldContain("Task :$task")
            }
        }
    }
}

private val IDE_TARGET_REGEX: Regex = Regex("""^k\d+_ij263_\d+$""")

private const val SANDBOX_PATH: String = "kotlin/compiler/devkit/compiler-library-ide"
