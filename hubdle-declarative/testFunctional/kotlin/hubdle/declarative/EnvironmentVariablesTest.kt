package hubdle.declarative

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

internal class EnvironmentVariablesTest {

    @Test
    fun `GIVEN the logging variable in the dot env file WHEN building THEN logs are printed`() {
        build("environment-variables/dot-env").shouldContain(HUBDLE_ENABLED_LOG)
    }

    @Test
    fun `GIVEN the logging property in local properties and dot env WHEN building THEN local properties win`() {
        build("environment-variables/local-properties").shouldContain(HUBDLE_ENABLED_LOG)
    }

    @Test
    fun `GIVEN the logging property in gradle properties and dot env WHEN building THEN dot env wins`() {
        build("environment-variables/gradle-properties").shouldContain(HUBDLE_ENABLED_LOG)
    }

    @Test
    fun `GIVEN the hubdle enabled variable set to false in the dot env file WHEN building THEN nothing is applied`() {
        val output: String = build("environment-variables/hubdle-enabled", LOGGING_ENABLED)
        output.shouldNotContain(HUBDLE_ENABLED_LOG)
        output.shouldNotContain("assemble -")
    }

    @Test
    fun `GIVEN the hubdle enabled environment variable set to false WHEN building THEN nothing is applied`() {
        val output: String =
            GradleBuilder.build(
                    xdlGradleVersion,
                    xdlSandbox("main-hubdle"),
                    mapOf("HUBDLE_ENABLED" to "false"),
                    "tasks",
                    LOGGING_ENABLED,
                )
                .output
        output.shouldNotContain(HUBDLE_ENABLED_LOG)
        output.shouldNotContain("assemble -")
    }
}

private const val LOGGING_ENABLED: String = "-Phubdle.logging.enabled=true"

private val HUBDLE_ENABLED_LOG: String = lifecycle("hubdle") { "Feature 'hubdle' enabled on ':'" }

private fun build(sandboxPath: String, vararg arguments: String): String =
    GradleBuilder.build(xdlGradleVersion, xdlSandbox(sandboxPath), "tasks", *arguments).output
