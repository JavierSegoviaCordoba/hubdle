package hubdle.declarative.config.testing

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import kotlin.test.Test

internal class HubdleConfigTestingRetryTest {

    @Test
    fun `GIVEN retry WHEN a test fails once THEN it is retried and the build passes`() {
        val output: String =
            GradleBuilder.build(
                    xdlGradleVersion,
                    xdlSandbox("$BASE_PATH/testing-retry"),
                    "test",
                    LOGGING_ENABLED,
                )
                .output
        output.shouldContain(
            lifecycle("testing") { "Task ':test' retries the failed tests up to 1 times" }
        )
        output.shouldContain("2 tests completed, 1 failed")
        output.shouldContain("BUILD SUCCESSFUL")
    }

    @Test
    fun `GIVEN retry without Develocity WHEN testing THEN the build fails`() {
        val output: String =
            GradleBuilder.buildAndFail(
                    xdlGradleVersion,
                    xdlSandbox("$BASE_PATH/testing-retry-without-build-scan"),
                    "test",
                    LOGGING_ENABLED,
                )
                .output
        output.shouldContain("Hubdle `testing.retry` needs the Develocity plugin")
    }
}

private const val BASE_PATH: String = "config/testing"

private const val LOGGING_ENABLED: String = "-Phubdle.logging.enabled=true"
