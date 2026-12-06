package hubdle.declarative.kotlin.features.powerassert

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

internal class HubdleKotlinFeaturesPowerAssertTest {

    @Test
    fun `GIVEN jvm WHEN testing THEN power assert is enabled by default`() {
        val output: String = buildAndFail("power-assert")
        output.shouldContain(POWER_ASSERT_ENABLED_LOG)
        output.shouldContain("assertTrue(foo == bar)")
        output.shouldContain("           |   |  |")
        output.shouldContain("           |   |  \"BAR\"")
        output.shouldContain("           |   false")
        output.shouldContain("           \"FOO\"")
    }

    @Test
    fun `GIVEN android library WHEN testing THEN power assert is enabled by default`() {
        val output: String = buildAndFail("power-assert-android-library")
        output.shouldContain(POWER_ASSERT_ENABLED_LOG)
        output.shouldContain("assertTrue(foo == bar)")
        output.shouldContain("           |   false")
    }

    @Test
    fun `GIVEN android application WHEN testing THEN power assert is enabled by default`() {
        val output: String = buildAndFail("power-assert-android-application")
        output.shouldContain(POWER_ASSERT_ENABLED_LOG)
        output.shouldContain("assertTrue(foo == bar)")
        output.shouldContain("           |   false")
    }

    @Test
    fun `GIVEN power assert functions WHEN testing THEN only those functions are transformed`() {
        val output: String = buildAndFail("power-assert-functions")
        output.shouldContain(POWER_ASSERT_ENABLED_LOG)
        output.shouldNotContain(DIAGRAM)
    }

    @Test
    fun `GIVEN power assert source sets WHEN testing THEN only those source sets are transformed`() {
        buildAndFail("power-assert-source-sets").shouldNotContain(DIAGRAM)
    }

    @Test
    fun `GIVEN power assert disabled WHEN testing THEN the assertions are not transformed`() {
        val output: String = buildAndFail("power-assert-disabled")
        output.shouldNotContain(POWER_ASSERT_ENABLED_LOG)
        output.shouldNotContain(DIAGRAM)
    }
}

private const val BASE_PATH: String = "kotlin/features/power-assert"

private const val DIAGRAM: String = "|   false"

private val POWER_ASSERT_ENABLED_LOG: String =
    lifecycle("powerAssert") { "Feature 'powerAssert' enabled on ':'" }

private fun buildAndFail(sandbox: String): String =
    GradleBuilder.buildAndFail(
            xdlGradleVersion,
            xdlSandbox("$BASE_PATH/$sandbox"),
            "tests",
            "-Phubdle.logging.enabled=true",
        )
        .output
