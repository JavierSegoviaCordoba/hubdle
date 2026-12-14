package com.javiersc.hubdle.project.config

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.file.shouldBeADirectory
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class CoverageTest : GradleTestKitTest() {

    @Test
    fun `coverage 1`() {
        gradleTestKitTest("config/coverage/1", name = "sandbox-project") {
            withArguments("build", "--no-scan")
            build().output.shouldContain("Isolated Projects is an incubating feature")
            build().output.shouldContain("Reusing configuration cache")

            projectDir.resolve("build/reports/kover/html").shouldBeADirectory()
            val content: String = projectDir.koverXmlReport.readText()
            content.shouldContain(libraryClass)
            content.shouldContain(rootClass)
            content.shouldNotContain("ATest")
            content.shouldNotContain("BTest")

            // The Sonar Gradle plugin is not compatible with Isolated Projects
            withArguments(
                "printSonarCoverage",
                "-Psandbox.sonar=true",
                "-Dorg.gradle.unsafe.isolated-projects=false",
                "--no-scan",
            )
            val key = "sonar.coverage.jacoco.aggregateXmlReportPaths="
            val jacocoLines: List<String> =
                build().output.lines().filter { line -> "jacoco" in line }
            jacocoLines.shouldHaveSize(1)
            // The temporary directory can be a link (macOS) or a short name (Windows)
            File(jacocoLines.single().removePrefix(key))
                .canonicalFile
                .shouldBe(projectDir.koverXmlReport.canonicalFile)
        }
    }

    private val File.koverXmlReport: File
        get() = resolve("build/reports/kover/report.xml")

    private val libraryClass: String =
        """name="com/kotlin/jvm/sandbox/project/library/BKt" sourcefilename="b.kt""""

    private val rootClass: String =
        """name="com/kotlin/jvm/sandbox/project/AKt" sourcefilename="a.kt""""
}
