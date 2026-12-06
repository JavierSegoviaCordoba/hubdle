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
        build(projectDir, "applyFormat").shouldContain(FORMAT_ENABLED_LOG)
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
    }

    @Test
    fun `GIVEN format targets WHEN applying the format THEN only the targets are formatted`() {
        val projectDir: File = xdlSandbox("config/format/targets")
        build(projectDir, "applyFormat")
            .shouldContain(lifecycle("format") { "Project ':' formats Kotlin with ktfmt '0.64'" })
        projectDir.resolve("main/kotlin/Format.kt").readText().shouldContain(FORMATTED)
        projectDir.resolve("main/kotlin/sub/Format.kt").readText().shouldContain(FORMATTED)
        projectDir.resolve("main/resources/Format.kt").readText().shouldNotContain(FORMATTED)
        projectDir.resolve("main/resources/sub/Format.kt").readText().shouldNotContain(FORMATTED)
    }

    @Test
    fun `GIVEN format disabled WHEN building THEN the format tasks are not registered`() {
        val output: String = build(xdlSandbox("config/format/format-disabled"), "tasks", "--all")
        output.shouldContain(CONFIG_ENABLED_LOG)
        output.shouldNotContain(FORMAT_ENABLED_LOG)
        output.shouldNotContain("checkFormat")
        output.shouldNotContain("spotless")
    }
}

private const val FORMATTED: String = "val hello = 1"

private val CONFIG_ENABLED_LOG: String = lifecycle("config") { "Feature 'config' enabled on ':'" }

private val FORMAT_ENABLED_LOG: String = lifecycle("format") { "Feature 'format' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
