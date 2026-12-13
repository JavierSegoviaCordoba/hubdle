package com.javiersc.hubdle.project.config

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.file.shouldBeADirectory
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

internal class AnalysisStateTest : GradleTestKitTest() {

    private val basePath = "config/analysis"

    @Test
    fun `analysis 1`() {
        gradleTestKitTest("$basePath/1") {
            gradlewArgumentFromTXT(stacktrace())
            val detektDir = projectDir.resolve("build/reports/detekt")
            detektDir.shouldBeADirectory()
            detektDir.resolve("detekt.md").shouldBeAFile()
            detektDir.resolve("detekt.html").shouldBeAFile()
            detektDir.resolve("detekt.sarif").shouldBeAFile()
            detektDir.resolve("detekt.xml").shouldBeAFile()
            detektDir.resolve("detekt.md").readText().shouldContain("ClassNaming")
            detektDir.resolve("detekt.md").readText().shouldNotContain("PackageNaming")
        }
    }
}
