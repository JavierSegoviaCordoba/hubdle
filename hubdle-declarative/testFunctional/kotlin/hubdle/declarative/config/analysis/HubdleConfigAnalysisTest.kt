package hubdle.declarative.config.analysis

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.file.shouldBeADirectory
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.file.shouldNotExist
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleConfigAnalysisTest {

    @Test
    fun `GIVEN analysis WHEN building THEN detekt generates the reports with the Hubdle config`() {
        val projectDir: File = xdlSandbox("config/analysis/analysis")
        build(projectDir, "build").shouldContain(ANALYSIS_ENABLED_LOG)
        val detektDir: File = projectDir.resolve("build/reports/detekt")
        detektDir.shouldBeADirectory()
        detektDir.resolve("detekt.md").shouldBeAFile()
        detektDir.resolve("detekt.html").shouldBeAFile()
        detektDir.resolve("detekt.sarif").shouldBeAFile()
        detektDir.resolve("detekt.xml").shouldBeAFile()
        detektDir.resolve("detekt.md").readText().shouldContain("ClassNaming")
        detektDir.resolve("detekt.md").readText().shouldNotContain("PackageNaming")
    }

    @Test
    fun `GIVEN analysis without ignoring failures WHEN building THEN the build fails`() {
        GradleBuilder.buildAndFail(
                xdlGradleVersion,
                xdlSandbox("config/analysis/ignore-failures"),
                "build",
            )
            .output
            .shouldContain("ClassNaming")
    }

    @Test
    fun `GIVEN includes and excludes WHEN building THEN detekt analyzes only the included files`() {
        val projectDir: File = xdlSandbox("config/analysis/includes-excludes")
        build(projectDir, "build")
        val report: String = projectDir.resolve("build/reports/detekt/detekt.md").readText()
        report.shouldContain("Included.kt")
        report.shouldNotContain("Excluded.kt")
        report.shouldNotContain("Other.kt")
    }

    @Test
    fun `GIVEN reports WHEN building THEN detekt generates only the enabled reports`() {
        val projectDir: File = xdlSandbox("config/analysis/reports")
        build(projectDir, "build").shouldContain(REPORTS_ENABLED_LOG)
        val detektDir: File = projectDir.resolve("build/reports/detekt")
        detektDir.resolve("detekt.md").shouldNotExist()
        detektDir.resolve("detekt.html").shouldBeAFile()
        detektDir.resolve("detekt.sarif").shouldNotExist()
        detektDir.resolve("detekt.xml").shouldBeAFile()
    }

    @Test
    fun `GIVEN reports disabled WHEN building THEN detekt generates every report`() {
        val projectDir: File = xdlSandbox("config/analysis/reports-disabled")
        build(projectDir, "build").shouldNotContain(REPORTS_ENABLED_LOG)
        val detektDir: File = projectDir.resolve("build/reports/detekt")
        detektDir.resolve("detekt.md").shouldBeAFile()
        detektDir.resolve("detekt.html").shouldBeAFile()
        detektDir.resolve("detekt.sarif").shouldBeAFile()
        detektDir.resolve("detekt.xml").shouldBeAFile()
    }

    @Test
    fun `GIVEN analysis disabled WHEN building THEN detekt is not applied`() {
        val output: String =
            build(xdlSandbox("config/analysis/analysis-disabled"), "tasks", "--all")
        output.shouldContain(CONFIG_ENABLED_LOG)
        output.shouldNotContain(ANALYSIS_ENABLED_LOG)
        output.shouldNotContain("detekt")
    }
}

private val CONFIG_ENABLED_LOG: String = lifecycle("config") { "Feature 'config' enabled on ':'" }

private val ANALYSIS_ENABLED_LOG: String =
    lifecycle("analysis") { "Feature 'analysis' enabled on ':'" }

private val REPORTS_ENABLED_LOG: String =
    lifecycle("reports") { "Feature 'reports' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
