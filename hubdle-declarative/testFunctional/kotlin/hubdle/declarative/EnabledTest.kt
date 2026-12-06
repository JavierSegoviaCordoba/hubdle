package hubdle.declarative

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

internal class EnabledTest {

    @Test
    fun `GIVEN loggingEnabled set to true WHEN building THEN logs are printed`() {
        buildWithoutLogs("enabled/bool").shouldContain(HUBDLE_ENABLED_LOG)
    }

    @Test
    fun `GIVEN a missing gradle property WHEN building THEN the enabled value of the record is used`() {
        build("enabled/gradle-property-missing").shouldBeApplied()
    }

    @Test
    fun `GIVEN a gradle property WHEN building THEN it sets the enabled value`() {
        build("enabled/gradle-property").shouldNotBeApplied()
    }

    @Test
    fun `GIVEN a gradle property AND the variable in the dot env file WHEN building THEN it is not read`() {
        build("enabled/gradle-property-dot-env").shouldNotBeApplied()
    }

    @Test
    fun `GIVEN a gradle property in camel case WHEN building THEN its uppercase name with underscores is read`() {
        build("enabled/camel-case", "-PHUBDLE_TEST_FEATURE_ENABLED=true").shouldBeApplied()
    }

    @Test
    fun `GIVEN a gradle property with an underscore in a segment WHEN building THEN its name with dots is read`() {
        build("enabled/underscore", "-Phubdle.test.enabled=true").shouldBeApplied()
    }

    @Test
    fun `GIVEN an environment variable in the dot env file WHEN building THEN it sets the enabled value`() {
        build("enabled/environment-variable").shouldBeApplied()
    }

    @Test
    fun `GIVEN an environment variable AND the property in gradle properties WHEN building THEN it is not read`() {
        build("enabled/environment-variable-gradle-properties").shouldNotBeApplied()
    }

    @Test
    fun `GIVEN a property or environment variable WHEN building THEN the property name is the variable name`() {
        build("enabled/property-or-environment-variable").shouldBeApplied()
    }

    @Test
    fun `GIVEN a property or environment variable with a variable WHEN building THEN the variable is read`() {
        build("enabled/property-or-environment-variable-name").shouldBeApplied()
    }

    @Test
    fun `GIVEN a gradle property with an invalid boolean WHEN building THEN it fails`() {
        GradleBuilder.buildAndFail(xdlGradleVersion, xdlSandbox("enabled/invalid-boolean"), "tasks")
            .output
            .shouldContain("'hubdle.test.invalid' must be 'true' or 'false', but it is 'yes'")
    }

    @Test
    fun `GIVEN enabled from a gradle property WHEN the property is true THEN hubdle is applied`() {
        buildWithoutLogs("enabled/logging-environment-variable", "-PMY_HUBDLE_ENABLED=true")
            .shouldContain(HUBDLE_ENABLED_LOG)
    }

    @Test
    fun `GIVEN enabled from a gradle property WHEN the property is missing THEN its enabled value is used`() {
        buildWithoutLogs("enabled/logging-environment-variable")
            .shouldNotContain(HUBDLE_ENABLED_LOG)
    }
}

private val HUBDLE_ENABLED_LOG: String = lifecycle("hubdle") { "Feature 'hubdle' enabled on ':'" }

private fun build(sandboxPath: String, vararg arguments: String): String =
    buildWithoutLogs(sandboxPath, "-Phubdle.logging.enabled=true", *arguments)

private fun buildWithoutLogs(sandboxPath: String, vararg arguments: String): String =
    GradleBuilder.build(xdlGradleVersion, xdlSandbox(sandboxPath), "tasks", *arguments).output

private fun String.shouldBeApplied() {
    shouldContain(HUBDLE_ENABLED_LOG)
    shouldContain("assemble -")
}

private fun String.shouldNotBeApplied() {
    shouldNotContain(HUBDLE_ENABLED_LOG)
    shouldNotContain("assemble -")
}
