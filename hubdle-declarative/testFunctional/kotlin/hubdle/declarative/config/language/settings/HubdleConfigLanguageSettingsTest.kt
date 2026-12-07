package hubdle.declarative.config.language.settings

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldContainInOrder
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

internal class HubdleConfigLanguageSettingsTest {

    @Test
    fun `GIVEN opt-in annotations and shortcuts WHEN building THEN the annotations are opted in`() {
        build("config/language-settings/opt-in")
            .shouldContainInOrder(
                LANGUAGE_SETTINGS_ENABLED_LOG,
                optInLog("kotlin.ExperimentalStdlibApi"),
                optInLog("kotlin.RequiresOptIn"),
                optInLog("org.example.SomeAnnotation"),
            )
    }

    @Test
    fun `GIVEN language settings disabled WHEN building THEN nothing is opted in`() {
        val output: String = build("config/language-settings/language-settings-disabled")
        output.shouldContain(CONFIG_ENABLED_LOG)
        output.shouldNotContain(LANGUAGE_SETTINGS_ENABLED_LOG)
        output.shouldNotContain(optInLog("kotlin.ExperimentalStdlibApi"))
    }

    @Test
    fun `GIVEN an opt-in annotation and Kotlin WHEN building THEN the compilation opts in`() {
        build("config/language-settings/kotlin", "build")
            .shouldContainInOrder(
                LANGUAGE_SETTINGS_ENABLED_LOG,
                optInLog("com.kotlin.jvm.SandboxApi"),
            )
    }

    @Test
    fun `GIVEN language settings disabled and Kotlin WHEN building THEN the compilation fails`() {
        GradleBuilder.buildAndFail(
                xdlGradleVersion,
                xdlSandbox("config/language-settings/kotlin-language-settings-disabled"),
                "build",
            )
            .output
            .shouldContain("This declaration needs opt-in")
    }

    @Test
    fun `GIVEN an opt-in annotation and android library WHEN building THEN it opts in`() {
        build("config/language-settings/kotlin-android-library", "build")
            .shouldContainInOrder(
                LANGUAGE_SETTINGS_ENABLED_LOG,
                optInLog("com.kotlin.jvm.SandboxApi"),
            )
    }
}

private val CONFIG_ENABLED_LOG: String = lifecycle("config") { "Feature 'config' enabled on ':'" }

private val LANGUAGE_SETTINGS_ENABLED_LOG: String =
    lifecycle("languageSettings") { "Feature 'languageSettings' enabled on ':'" }

private fun optInLog(annotationName: String): String =
    lifecycle("languageSettings") { "Project ':' opts in to '$annotationName'" }

private fun build(sandboxPath: String, task: String = "assemble"): String =
    GradleBuilder.build(
            xdlGradleVersion,
            xdlSandbox(sandboxPath),
            task,
            "-Phubdle.logging.enabled=true",
        )
        .output
