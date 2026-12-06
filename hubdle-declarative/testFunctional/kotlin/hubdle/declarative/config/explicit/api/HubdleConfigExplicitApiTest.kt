package hubdle.declarative.config.explicit.api

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldContainInOrder
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

internal class HubdleConfigExplicitApiTest {

    @Test
    fun `GIVEN explicit API WHEN building THEN the mode is strict`() {
        build("config/explicit-api/strict")
            .shouldContainInOrder(EXPLICIT_API_ENABLED_LOG, modeLog("strict"))
    }

    @Test
    fun `GIVEN explicit API with the warning mode WHEN building THEN the mode is warning`() {
        build("config/explicit-api/warning")
            .shouldContainInOrder(EXPLICIT_API_ENABLED_LOG, modeLog("warning"))
    }

    @Test
    fun `GIVEN explicit API disabled WHEN building THEN the mode is not set`() {
        val output: String = build("config/explicit-api/explicit-api-disabled")
        output.shouldContain(CONFIG_ENABLED_LOG)
        output.shouldNotContain(EXPLICIT_API_ENABLED_LOG)
        output.shouldNotContain(modeLog("strict"))
    }

    @Test
    fun `GIVEN explicit API and Kotlin WHEN building THEN the compilation fails`() {
        GradleBuilder.buildAndFail(
                xdlGradleVersion,
                xdlSandbox("config/explicit-api/kotlin-strict"),
                "build",
            )
            .output
            .shouldContainInOrder(E_PREFIX, VISIBILITY_MESSAGE)
    }

    @Test
    fun `GIVEN the warning mode and Kotlin WHEN building THEN there is a warning`() {
        build("config/explicit-api/kotlin-warning", "build")
            .shouldContainInOrder(W_PREFIX, VISIBILITY_MESSAGE)
    }

    @Test
    fun `GIVEN explicit API disabled and Kotlin WHEN building THEN visibility is not required`() {
        build("config/explicit-api/kotlin-explicit-api-disabled", "build")
            .shouldNotContain(VISIBILITY_MESSAGE)
    }

    @Test
    fun `GIVEN explicit API and android library WHEN building THEN the compilation fails`() {
        GradleBuilder.buildAndFail(
                xdlGradleVersion,
                xdlSandbox("config/explicit-api/kotlin-strict-android-library"),
                "build",
            )
            .output
            .shouldContainInOrder(E_PREFIX, VISIBILITY_MESSAGE)
    }
}

private const val E_PREFIX: String = "e: "

private const val W_PREFIX: String = "w: "

private const val VISIBILITY_MESSAGE: String = "Visibility must be specified in explicit API mode"

private val CONFIG_ENABLED_LOG: String = lifecycle("config") { "Feature 'config' enabled on ':'" }

private val EXPLICIT_API_ENABLED_LOG: String =
    lifecycle("explicitApi") { "Feature 'explicitApi' enabled on ':'" }

private fun modeLog(mode: String): String =
    lifecycle("explicitApi") { "Project ':' has set the explicit API mode to '$mode'" }

private fun build(sandboxPath: String, task: String = "assemble"): String =
    GradleBuilder.build(
            xdlGradleVersion,
            xdlSandbox(sandboxPath),
            task,
            "-Phubdle.logging.enabled=true",
        )
        .output
