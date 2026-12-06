package hubdle.declarative.kotlin.jvm

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinJvmFeaturesIntellijTest {

    @Test
    fun `GIVEN intellij plugin WHEN reporting the IntelliJ Platform THEN the plugin is configured`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/intellij-plugin")
        val output: String = build(projectDir, "generateChangelogHtml", *REPORTS)
        output.shouldContain(INTELLIJ_ENABLED_LOG)
        output.shouldContain(PLUGIN_ENABLED_LOG)
        output.shouldContain(pluginLog(version = "2025.3", sinceBuild = "253"))
        projectDir.infoReport.shouldContain(""""version": "2025.3"""")
        projectDir.distributionReport.apply {
            shouldContain(""""name": "Hubdle IntelliJ plugin"""")
            shouldContain(""""version": "0.1.0"""")
            shouldContain("A fixed bug")
        }
    }

    @Test
    fun `GIVEN intellij plugin properties WHEN reporting the IntelliJ Platform THEN they are used`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/intellij-plugin-properties")
        val output: String = build(projectDir, *REPORTS)
        output.shouldContain(pluginLog(version = "2025.2", sinceBuild = "252"))
        projectDir.infoReport.shouldContain(""""version": "2025.2"""")
        projectDir.distributionReport.shouldContain(""""changeNotes": "No changelog found"""")
    }

    @Test
    fun `GIVEN intellij plugin disabled WHEN listing the tasks THEN there are no plugin tasks`() {
        val output: String =
            build(xdlSandbox("$BASE_PATH/intellij-plugin-disabled"), "tasks", "--all")
        output.shouldContain(INTELLIJ_ENABLED_LOG)
        output.shouldNotContain(PLUGIN_ENABLED_LOG)
        output.shouldNotContain("verifyPlugin")
        output.shouldNotContain("runIde")
    }
}

private const val BASE_PATH: String = "kotlin/jvm/features/intellij"

private val REPORTS: Array<String> = arrayOf("intellijPlatformInfo", "intellijPlatformDistribution")

private val INTELLIJ_ENABLED_LOG: String =
    lifecycle("intellij") { "Feature 'intellij' enabled on ':'" }

private val PLUGIN_ENABLED_LOG: String = lifecycle("plugin") { "Feature 'plugin' enabled on ':'" }

private fun pluginLog(version: String, sinceBuild: String): String =
    lifecycle("plugin") {
        "Project ':' builds an IntelliJ plugin for IntelliJ IDEA '$version' since build '$sinceBuild'"
    }

private val File.infoReport: String
    get() = resolve("build/reports/intellij-platform/info.json").readText()

private val File.distributionReport: String
    get() = resolve("build/reports/intellij-platform/distribution.json").readText()

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
