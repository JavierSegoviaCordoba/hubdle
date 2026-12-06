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
}

private val CONFIG_ENABLED_LOG: String = lifecycle("config") { "Feature 'config' enabled on ':'" }

private val LANGUAGE_SETTINGS_ENABLED_LOG: String =
    lifecycle("languageSettings") { "Feature 'languageSettings' enabled on ':'" }

private fun optInLog(annotationName: String): String =
    lifecycle("languageSettings") { "Project ':' opts in to '$annotationName'" }

private fun build(sandboxPath: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            xdlSandbox(sandboxPath),
            "assemble",
            "-Phubdle.logging.enabled=true",
        )
        .output
