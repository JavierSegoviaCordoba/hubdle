package hubdle.declarative.config.format

import com.autonomousapps.kit.GradleBuilder
import com.javiersc.kotlin.stdlib.fifth
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldContainInOrder
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleConfigFormatTest {

    @Test
    fun `GIVEN format WHEN applying the format THEN the Kotlin files are formatted`() {
        val projectDir: File = xdlSandbox("config/format/apply")
        build(projectDir, "applyFormat")
            .shouldContainInOrder(FORMAT_ENABLED_LOG, ktfmtLog(CATALOG_KTFMT_VERSION))
        projectDir
            .resolve("main/kotlin/Format.kt")
            .readLines()
            .fifth()
            .shouldBe("const val format = 1")
    }

    @Test
    fun `GIVEN format WHEN checking THEN the format tasks are run`() {
        val projectDir: File = xdlSandbox("config/format/tasks")
        build(projectDir, "check", "--dry-run").apply {
            shouldContainInOrder(
                ":spotlessKotlinCheck SKIPPED",
                ":checkKotlinFormat SKIPPED",
                ":checkFormat SKIPPED",
                ":check SKIPPED",
            )
            shouldContainInOrder(":spotlessCheck SKIPPED", ":checkFormat SKIPPED")
        }
        build(projectDir, "applyFormat", "--dry-run").apply {
            shouldContainInOrder(
                ":spotlessKotlinApply SKIPPED",
                ":applyKotlinFormat SKIPPED",
                ":applyFormat SKIPPED",
            )
            shouldContainInOrder(":spotlessApply SKIPPED", ":applyFormat SKIPPED")
        }
        build(projectDir, "fixChecks", "--dry-run")
            .shouldContainInOrder(":applyFormat SKIPPED", ":fixChecks SKIPPED")
    }

    @Test
    fun `GIVEN format without Kotlin WHEN checking THEN no Kotlin format task is registered`() {
        val projectDir: File = xdlSandbox("config/format/tasks-without-kotlin")
        build(projectDir, "check", "--dry-run")
            .shouldContainInOrder(
                ":spotlessCheck SKIPPED",
                ":checkFormat SKIPPED",
                ":check SKIPPED",
            )
        build(projectDir, "tasks", "--all").apply {
            shouldContain("checkFormat")
            shouldContain("applyFormat")
            shouldNotContain("checkKotlinFormat")
            shouldNotContain("applyKotlinFormat")
        }
    }

    @Test
    fun `GIVEN format and Kotlin WHEN applying the format THEN the Kotlin sources are formatted`() {
        assertFormattedTargets("config/format/targets")
    }

    @Test
    fun `GIVEN includes and excludes WHEN applying the format THEN only they are formatted`() {
        assertFormattedTargets("config/format/includes-excludes")
    }

    @Test
    fun `GIVEN format disabled WHEN building THEN the format tasks are not registered`() {
        val output: String = build(xdlSandbox("config/format/format-disabled"), "tasks", "--all")
        output.shouldContain(CONFIG_ENABLED_LOG)
        output.shouldNotContain(FORMAT_ENABLED_LOG)
        output.shouldNotContain("checkFormat")
        output.shouldNotContain("spotless")
    }

    @Test
    fun `GIVEN format and android library WHEN applying the format THEN Kotlin is formatted`() {
        val projectDir: File = xdlSandbox("config/format/apply-android-library")
        build(projectDir, "applyFormat")
            .shouldContainInOrder(
                FORMAT_ENABLED_LOG,
                ktfmtLog(CATALOG_KTFMT_VERSION),
                ":applyKotlinFormat",
            )
        projectDir
            .resolve("main/kotlin/Format.kt")
            .readLines()
            .fifth()
            .shouldBe("const val format = 1")
    }
}

private const val FORMATTED: String = "val hello = 1"

private val CATALOG_KTFMT_VERSION: String =
    checkNotNull(System.getProperty("hubdle.catalog.ktfmt.version")) {
        "The 'hubdle.catalog.ktfmt.version' system property is missing"
    }

private val CONFIG_ENABLED_LOG: String = lifecycle("config") { "Feature 'config' enabled on ':'" }

private val FORMAT_ENABLED_LOG: String = lifecycle("format") { "Feature 'format' enabled on ':'" }

private fun ktfmtLog(version: String): String =
    lifecycle("format") { "Project ':' formats Kotlin with ktfmt '$version'" }

private fun assertFormattedTargets(sandboxPath: String) {
    val projectDir: File = xdlSandbox(sandboxPath)
    build(projectDir, "applyFormat").shouldContain(ktfmtLog("0.64"))
    projectDir.resolve("main/kotlin/Format.kt").readText().shouldContain(FORMATTED)
    projectDir.resolve("main/kotlin/sub/Format.kt").readText().shouldContain(FORMATTED)
    projectDir.resolve("main/resources/Format.kt").readText().shouldNotContain(FORMATTED)
    projectDir.resolve("main/resources/sub/Format.kt").readText().shouldNotContain(FORMATTED)
}

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
