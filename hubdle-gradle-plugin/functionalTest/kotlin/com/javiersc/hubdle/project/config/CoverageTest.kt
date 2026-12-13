package com.javiersc.hubdle.project.config

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.file.shouldBeADirectory
import io.kotest.matchers.file.shouldNotExist
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class CoverageTest : GradleTestKitTest() {

    private val basePath = "config/coverage"

    @Test
    fun `coverage 1`() {
        gradleTestKitTest("$basePath/1", name = "sandbox-project") {
            gradlewArgumentFromTXT()
            projectDir.resolve("build/reports/kover/html").shouldBeADirectory()
            val content: String = projectDir.koverXmlReport.readText()
            content.shouldContain(libraryClass)
            content.shouldContain(rootClass)
            content.shouldNotContain("ATest")
            content.shouldNotContain("BTest")
        }
    }

    @Test
    fun `coverage disabled by default 1`() {
        gradleTestKitTest("$basePath/disabled-by-default-1", name = "sandbox-project") {
            gradlewArgumentFromTXT()
            projectDir.resolve("build/reports/kover").shouldNotExist()
        }
    }

    @Test
    fun `coverage kover 1`() {
        gradleTestKitTest("$basePath/kover-1", name = "sandbox-project") {
            gradlewArgumentFromTXT()
            val content: String = projectDir.koverXmlReport.readText()
            content.shouldNotContain(libraryClass)
            content.shouldContain(rootClass)
        }
    }

    @Test
    fun `coverage configuration cache 1`() {
        gradleTestKitTest("$basePath/configuration-cache-1", name = "sandbox-project") {
            withArgumentsFromTXT()
            build()
            build().output.shouldContain("Reusing configuration cache")
            val content: String = projectDir.koverXmlReport.readText()
            content.shouldContain(libraryClass)
            content.shouldContain(rootClass)
        }
    }

    @Test
    fun `coverage isolated projects 1`() {
        gradleTestKitTest("$basePath/isolated-projects-1", name = "sandbox-project") {
            withArgumentsFromTXT()
            build().output.shouldContain("Isolated Projects is an incubating feature")
            build().output.shouldContain("Reusing configuration cache")
            val content: String = projectDir.koverXmlReport.readText()
            content.shouldContain(libraryClass)
            content.shouldContain(rootClass)
        }
    }

    @Test
    fun `coverage sonar 1`() {
        gradleTestKitTest("$basePath/sonar-1", name = "sandbox-project") {
            val key = "sonar.coverage.jacoco.aggregateXmlReportPaths="
            val jacocoLines: List<String> =
                gradlewArgumentFromTXT().output.lines().filter { line -> "jacoco" in line }
            jacocoLines.shouldHaveSize(1)
            // The temporary directory can be a link (macOS) or a short name (Windows)
            File(jacocoLines.single().removePrefix(key))
                .canonicalFile
                .shouldBe(projectDir.koverXmlReport.canonicalFile)
        }
    }

    @Test
    fun `coverage sonar disabled 1`() {
        gradleTestKitTest("$basePath/sonar-disabled-1", name = "sandbox-project") {
            gradlewArgumentFromTXT().output.shouldNotContain("jacoco")
        }
    }

    private val File.koverXmlReport: File
        get() = resolve("build/reports/kover/report.xml")

    private val libraryClass: String =
        """name="com/kotlin/jvm/sandbox/project/library/BKt" sourcefilename="b.kt""""

    private val rootClass: String =
        """name="com/kotlin/jvm/sandbox/project/AKt" sourcefilename="a.kt""""
}
