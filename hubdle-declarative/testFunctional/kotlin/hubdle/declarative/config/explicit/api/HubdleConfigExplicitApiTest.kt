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
}

private val CONFIG_ENABLED_LOG: String = lifecycle("config") { "Feature 'config' enabled on ':'" }

private val EXPLICIT_API_ENABLED_LOG: String =
    lifecycle("explicitApi") { "Feature 'explicitApi' enabled on ':'" }

private fun modeLog(mode: String): String =
    lifecycle("explicitApi") { "Project ':' has set the explicit API mode to '$mode'" }

private fun build(sandboxPath: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            xdlSandbox(sandboxPath),
            "assemble",
            "-Phubdle.logging.enabled=true",
        )
        .output
