package hubdle.declarative

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.HubdleProperties
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

internal class HubdleDeclarativeTest {

    @Test
    fun `GIVEN a project WHEN hubdle is applied AND logging is enabled THEN hubdle declarative logs are printed`() {
        val output: String =
            GradleBuilder.build(
                    xdlGradleVersion,
                    xdlSandbox("main-hubdle"),
                    "build",
                    "-P$LOGGING_ENABLED",
                )
                .output
        output.shouldContain(HUBDLE_ENABLED_LOG)
        output.shouldContain("> Task :assemble")
    }

    @Test
    fun `GIVEN a project WHEN hubdle is disabled THEN nothing is applied`() {
        val output: String =
            GradleBuilder.build(
                    xdlGradleVersion,
                    xdlSandbox("hubdle-disabled"),
                    "tasks",
                    "-P$LOGGING_ENABLED",
                )
                .output
        output.shouldNotContain(HUBDLE_ENABLED_LOG)
        output.shouldNotContain("assemble -")
    }
}

private const val LOGGING_ENABLED: String = "${HubdleProperties.Logging.Enabled}=true"

private val HUBDLE_ENABLED_LOG: String = lifecycle("hubdle") { "Feature 'hubdle' enabled on ':'" }
