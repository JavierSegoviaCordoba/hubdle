package hubdle.declarative.kotlin.features

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

internal class HubdleKotlinFeaturesTest {

    @Test
    fun `GIVEN kotlin without features WHEN building THEN features is enabled by default`() {
        build("kotlin/features/features-default").shouldContain(FEATURES_ENABLED_LOG)
    }

    @Test
    fun `GIVEN features disabled WHEN building THEN its features are not applied`() {
        val output: String = build("kotlin/features/features-disabled")
        output.shouldNotContain(FEATURES_ENABLED_LOG)
        output.shouldNotContain(COROUTINES_ENABLED_LOG)
    }
}

private val FEATURES_ENABLED_LOG: String =
    lifecycle("features") { "Feature 'features' enabled on ':'" }

private val COROUTINES_ENABLED_LOG: String =
    lifecycle("coroutines") { "Feature 'coroutines' enabled on ':'" }

private fun build(sandboxPath: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            xdlSandbox(sandboxPath),
            "build",
            "-Phubdle.logging.enabled=true",
        )
        .output
