package com.javiersc.hubdle.project.config

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.string.shouldContain
import java.io.File
import kotlin.test.Test

internal class BinaryCompatibilityStateTest : GradleTestKitTest() {

    private val basePath = "config/binary-compatibility-validator"

    @Test
    fun `binary compatibility validator jvm 1`() {
        gradleTestKitTest("$basePath/jvm-1", name = "sandbox-project") {
            gradlewArgumentFromTXT()
            val rootApiFile: File = projectDir.resolve("api/sandbox-project.api")
            rootApiFile.shouldBeAFile()
            rootApiFile
                .readText()
                .shouldContain(
                    """
                    |public final class com/kotlin/jvm/sandbox/project/Main {
                    |	public fun <init> ()V
                    |}
                    """
                        .trimMargin()
                )

            val libraryApiFile: File = projectDir.resolve("library/api/library.api")
            libraryApiFile.shouldBeAFile()
            libraryApiFile
                .readText()
                .shouldContain(
                    """
                    |public final class com/kotlin/jvm/sandbox/project/library/Main {
                    |	public fun <init> ()V
                    |}
                    """
                        .trimMargin()
                )

            withArguments("checkKotlinAbi", "--no-scan").build()

            projectDir
                .resolve("library/main/kotlin/BinaryCompatibilityValidator.kt")
                .appendText("\nclass Other\n")
            withArguments("check", "--no-scan")
                .buildAndFail()
                .output
                .shouldContain("Task :library:checkKotlinAbi FAILED")

            withArguments("updateKotlinAbi", "--no-scan").build()
            libraryApiFile
                .readText()
                .shouldContain("public final class com/kotlin/jvm/sandbox/project/library/Other {")
            withArguments("check", "--no-scan").build()
        }
    }

    @Test
    fun `binary compatibility validator multiplatform 1`() {
        gradleTestKitTest("$basePath/multiplatform-1", name = "sandbox-project") {
            gradlewArgumentFromTXT()
            val jvmApiFile: File = projectDir.resolve("api/sandbox-project.api")
            jvmApiFile.shouldBeAFile()
            jvmApiFile
                .readText()
                .shouldContain(
                    """
                    |public final class com/kotlin/multiplatform/sandbox/project/Main {
                    |	public fun <init> ()V
                    |}
                    """
                        .trimMargin()
                )

            val klibApiFile: File = projectDir.resolve("api/sandbox-project.klib.api")
            klibApiFile.shouldBeAFile()
            klibApiFile
                .readText()
                .shouldContain("final class com.kotlin.multiplatform.sandbox.project/Main {")

            withArguments("checkKotlinAbi", "--no-scan").build()

            projectDir
                .resolve("common/main/kotlin/BinaryCompatibilityValidator.kt")
                .appendText("\nclass Other\n")
            withArguments("check", "--no-scan")
                .buildAndFail()
                .output
                .shouldContain("Task :checkKotlinAbi FAILED")

            withArguments("updateKotlinAbi", "--no-scan").build()
            jvmApiFile
                .readText()
                .shouldContain(
                    "public final class com/kotlin/multiplatform/sandbox/project/Other {"
                )
            klibApiFile
                .readText()
                .shouldContain("final class com.kotlin.multiplatform.sandbox.project/Other {")
            withArguments("check", "--no-scan").build()
        }
    }
}
