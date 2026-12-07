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
    fun `GIVEN detekt WHEN building THEN detekt generates the reports with the Hubdle config`() {
        val projectDir: File = xdlSandbox("config/analysis/analysis")
        val output: String = build(projectDir, "build")
        output.shouldContain(ANALYSIS_ENABLED_LOG)
        output.shouldContain(DETEKT_ENABLED_LOG)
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
    fun `GIVEN detekt without ignoring failures WHEN building THEN the build fails`() {
        GradleBuilder.buildAndFail(
                xdlGradleVersion,
                xdlSandbox("config/analysis/ignore-failures"),
                "build",
            )
            .output
            .shouldContain("ClassNaming")
    }

    @Test
    fun `GIVEN includes and excludes WHEN building THEN they are added to the detekt patterns`() {
        val projectDir: File = xdlSandbox("config/analysis/includes-excludes")
        build(projectDir, "build")
        val report: String = projectDir.resolve("build/reports/detekt/detekt.md").readText()
        report.shouldContain("Included.kt")
        report.shouldContain("Other.kt")
        report.shouldNotContain("Excluded.kt")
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
    fun `GIVEN reports disabled by property WHEN building THEN the reports are not configured`() {
        val output: String =
            build(
                xdlSandbox("config/analysis/analysis"),
                "tasks",
                "--all",
                "-Phubdle.config.analysis.detekt.reports.enabled=false",
            )
        output.shouldContain(DETEKT_ENABLED_LOG)
        output.shouldNotContain(REPORTS_ENABLED_LOG)
    }

    @Test
    fun `GIVEN detekt disabled WHEN building THEN detekt is not applied`() {
        val output: String = build(xdlSandbox("config/analysis/detekt-disabled"), "tasks", "--all")
        output.shouldContain(ANALYSIS_ENABLED_LOG)
        output.shouldNotContain(DETEKT_ENABLED_LOG)
        output.shouldNotContain(REPORTS_ENABLED_LOG)
        output.shouldNotContain("detektBaseline - ")
    }

    @Test
    fun `GIVEN analysis WHEN building THEN detekt with its reports and Sonar are applied`() {
        val output: String = build(xdlSandbox("config/analysis/analysis-default"), "tasks", "--all")
        output.shouldContain(ANALYSIS_ENABLED_LOG)
        output.shouldContain(DETEKT_ENABLED_LOG)
        output.shouldContain(REPORTS_ENABLED_LOG)
        output.shouldContain(SONAR_ENABLED_LOG)
        output.shouldContain("detektBaseline - ")
        output.shouldContain("sonar - ")
    }

    @Test
    fun `GIVEN analysis tools disabled WHEN building THEN detekt and Sonar are not applied`() {
        val output: String =
            build(xdlSandbox("config/analysis/analysis-tools-disabled"), "tasks", "--all")
        output.shouldContain(ANALYSIS_ENABLED_LOG)
        output.shouldNotContain("detekt")
        output.shouldNotContain("sonar")
    }

    @Test
    fun `GIVEN analysis disabled WHEN building THEN detekt and Sonar are not applied`() {
        val output: String =
            build(xdlSandbox("config/analysis/analysis-disabled"), "tasks", "--all")
        output.shouldContain(CONFIG_ENABLED_LOG)
        output.shouldNotContain(ANALYSIS_ENABLED_LOG)
        output.shouldNotContain("detekt")
        output.shouldNotContain("sonar")
    }

    @Test
    fun `GIVEN detekt and android library WHEN building THEN detekt analyzes the Kotlin sources`() {
        val projectDir: File = xdlSandbox("config/analysis/analysis-android-library")
        val output: String = build(projectDir, "build")
        output.shouldContain(DETEKT_ENABLED_LOG)
        val report: String = projectDir.resolve("build/reports/detekt/detekt.md").readText()
        report.shouldContain("ClassNaming")
        report.shouldNotContain("PackageNaming")
    }
}

private val CONFIG_ENABLED_LOG: String = lifecycle("config") { "Feature 'config' enabled on ':'" }

private val ANALYSIS_ENABLED_LOG: String =
    lifecycle("analysis") { "Feature 'analysis' enabled on ':'" }

private val DETEKT_ENABLED_LOG: String = lifecycle("detekt") { "Feature 'detekt' enabled on ':'" }

private val REPORTS_ENABLED_LOG: String =
    lifecycle("reports") { "Feature 'reports' enabled on ':'" }

private val SONAR_ENABLED_LOG: String = lifecycle("sonar") { "Feature 'sonar' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
