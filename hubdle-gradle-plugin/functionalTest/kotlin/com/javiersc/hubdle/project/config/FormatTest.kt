package com.javiersc.hubdle.project.config

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import com.javiersc.kotlin.stdlib.fifth
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test
import org.gradle.testkit.runner.BuildResult

internal class FormatTest : GradleTestKitTest() {

    private val basePath = "config/format"

    @Test
    fun `apply 1`() {
        gradleTestKitTest("$basePath/apply-1") {
            gradlewArgumentFromTXT()
            projectDir
                .resolve("main/kotlin/Format.kt")
                .readLines()
                .fifth()
                .shouldBe("const val format = 1")
        }
    }

    @Test
    fun `apply configuration cache 1`() {
        gradleTestKitTest("$basePath/apply-configuration-cache-1") {
            withArgumentsFromTXT()
            build()
            build()
            val newBuildFile: File = projectDir.resolve("build/new-directory/new-file.txt")
            newBuildFile.parentFile.mkdirs()
            newBuildFile.writeText("new file")
            build().output.shouldContain("Reusing configuration cache")
            val formatFile: File = projectDir.resolve("main/kotlin/Format.kt")
            val formattedContent: String = formatFile.readText().replace("format = 1", "format = 2")
            formattedContent.shouldNotContain("\r")
            formatFile.writeText(formattedContent)
            val result: BuildResult = build()
            result.output.shouldContain("Reusing configuration cache")
            formatFile.readText().shouldBe(formattedContent)
        }
    }
}
