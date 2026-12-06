package hubdle.declarative

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

internal class GradlePropertiesTest {

    @Test
    fun `GIVEN the logging property with dots, underscores or uppercase WHEN building THEN logs are printed`() {
        for (name: String in
            listOf(
                "HUBDLE.LOGGING.ENABLED",
                "hubdle_logging_enabled",
                "HUBDLE_LOGGING_ENABLED",
            )) {
            build("main-hubdle", "tasks", "-P$name=true").shouldContain(HUBDLE_ENABLED_LOG)
        }
    }

    @Test
    fun `GIVEN the logging property with another name in gradle properties WHEN building THEN logs are printed`() {
        build("gradle-properties/any-name", "tasks").shouldContain(HUBDLE_ENABLED_LOG)
    }

    @Test
    fun `GIVEN the logging property in local and gradle properties WHEN building THEN local properties win`() {
        build("gradle-properties/local-properties", "tasks").shouldContain(HUBDLE_ENABLED_LOG)
    }

    @Test
    fun `GIVEN the logging property in the command line and local properties WHEN building THEN command line wins`() {
        build("gradle-properties/local-properties", "tasks", "-PHUBDLE_LOGGING_ENABLED=false")
            .shouldNotContain(HUBDLE_ENABLED_LOG)
    }

    @Test
    fun `GIVEN the logging property with several names in the same file WHEN building THEN the exact name wins`() {
        build("gradle-properties/exact-name", "tasks").shouldContain(HUBDLE_ENABLED_LOG)
    }

    @Test
    fun `GIVEN the logging property with several names and values in the same file WHEN building THEN it fails`() {
        buildAndFail("gradle-properties/conflicting-names", "tasks")
            .shouldContain("'hubdle.logging.enabled' has conflicting values")
    }

    @Test
    fun `GIVEN the hubdle enabled property set to false in local properties WHEN building THEN nothing is applied`() {
        val output: String =
            build("gradle-properties/hubdle-enabled", "tasks", "-Phubdle.logging.enabled=true")
        output.shouldNotContain(HUBDLE_ENABLED_LOG)
        output.shouldNotContain("assemble -")
    }

    @Test
    fun `GIVEN the hubdle enabled property set to false in the command line WHEN building THEN nothing is applied`() {
        val output: String =
            build("main-hubdle", "tasks", "-PHUBDLE_ENABLED=false", "-Phubdle.logging.enabled=true")
        output.shouldNotContain(HUBDLE_ENABLED_LOG)
        output.shouldNotContain("assemble -")
    }

    @Test
    fun `GIVEN the hubdle enabled property with an invalid boolean WHEN building THEN it fails`() {
        buildAndFail("gradle-properties/invalid-boolean", "tasks")
            .shouldContain("'hubdle.enabled' must be 'true' or 'false', but it is 'yes'")
    }
}

private val HUBDLE_ENABLED_LOG: String = lifecycle("hubdle") { "Feature 'hubdle' enabled on ':'" }

private fun build(sandboxPath: String, vararg arguments: String): String =
    GradleBuilder.build(xdlGradleVersion, xdlSandbox(sandboxPath), *arguments).output

private fun buildAndFail(sandboxPath: String, vararg arguments: String): String =
    GradleBuilder.buildAndFail(xdlGradleVersion, xdlSandbox(sandboxPath), *arguments).output
