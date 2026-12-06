package hubdle.declarative.config.coverage

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldContainInOrder
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleConfigCoverageTest {

    @Test
    fun `GIVEN coverage WHEN building THEN the root report merges the projects coverage`() {
        val projectDir: File = xdlSandbox("config/coverage/coverage")
        build(projectDir, "build").shouldContain(COVERAGE_ENABLED_LOG)
        projectDir.resolve("build/reports/kover/html/index.html").shouldBeAFile()
        val report: String = projectDir.resolve("build/reports/kover/xml/report.xml").readText()
        report.shouldContain(
            "name=\"com/kotlin/jvm/sandbox/project/library/BKt\" sourcefilename=\"b.kt\""
        )
        report.shouldContain("name=\"com/kotlin/jvm/sandbox/project/AKt\" sourcefilename=\"a.kt\"")
        report.shouldNotContain("ATest")
    }

    @Test
    fun `GIVEN coverage WHEN running the tests THEN the Kover reports are generated`() {
        build(xdlSandbox("config/coverage/coverage"), "tests", "--dry-run")
            .shouldContainInOrder(
                ":koverHtmlReport SKIPPED",
                ":koverXmlReport SKIPPED",
                ":koverReport SKIPPED",
                ":tests SKIPPED",
            )
    }

    @Test
    fun `GIVEN jacoco WHEN building THEN the coverage is measured with JaCoCo`() {
        val projectDir: File = xdlSandbox("config/coverage/jacoco")
        build(projectDir, "build")
            .shouldContain(lifecycle("coverage") { "Project ':' uses JaCoCo '0.8.14'" })
        projectDir
            .resolve("build/reports/kover/xml/report.xml")
            .readText()
            .shouldContain("name=\"com/kotlin/jvm/sandbox/project/AKt\" sourcefilename=\"a.kt\"")
    }

    @Test
    fun `GIVEN coverage disabled WHEN building THEN Kover is not applied`() {
        val output: String =
            build(xdlSandbox("config/coverage/coverage-disabled"), "tasks", "--all")
        output.shouldContain(CONFIG_ENABLED_LOG)
        output.shouldNotContain(COVERAGE_ENABLED_LOG)
        output.shouldNotContain("kover")
    }

    @Test
    fun `GIVEN coverage and android libraries WHEN building THEN the root report merges them`() {
        val projectDir: File = xdlSandbox("config/coverage/coverage-android-library")
        build(projectDir, "build").shouldContain(COVERAGE_ENABLED_LOG)
        val report: String = projectDir.resolve("build/reports/kover/xml/report.xml").readText()
        report.shouldContain(
            "name=\"com/kotlin/jvm/sandbox/project/library/BKt\" sourcefilename=\"b.kt\""
        )
        report.shouldContain("name=\"com/kotlin/jvm/sandbox/project/AKt\" sourcefilename=\"a.kt\"")
        report.shouldNotContain("ATest")
    }
}

private val CONFIG_ENABLED_LOG: String = lifecycle("config") { "Feature 'config' enabled on ':'" }

private val COVERAGE_ENABLED_LOG: String =
    lifecycle("coverage") { "Feature 'coverage' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
