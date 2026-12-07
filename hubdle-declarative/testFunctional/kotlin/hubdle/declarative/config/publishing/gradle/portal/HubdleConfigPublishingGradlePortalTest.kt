package hubdle.declarative.config.publishing.gradle.portal

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

internal class HubdleConfigPublishingGradlePortalTest {

    @Test
    fun `GIVEN publishing WHEN it is not a Gradle plugin THEN the Plugin Publish plugin is not applied`() {
        val output: String = build("gradle-portal")
        output.shouldContain(GRADLE_PORTAL_ENABLED_LOG)
        output.shouldContain("publishToMavenLocal")
        output.shouldNotContain(PUBLISH_PLUGINS)
    }

    @Test
    fun `GIVEN publishing WHEN it is a Gradle plugin THEN the Plugin Publish plugin publishes only semver versions`() {
        val output: String = build("gradle-portal-gradle-plugin")
        output.shouldContain(GRADLE_PORTAL_ENABLED_LOG)
        output.shouldContain(PUBLISH_PLUGINS)
        val dryRun: String =
            GradleBuilder.build(
                    xdlGradleVersion,
                    xdlSandbox("$BASE_PATH/gradle-portal-gradle-plugin"),
                    PUBLISH_PLUGINS,
                    "--dry-run",
                )
                .output
        val checkIsSemver: Int = dryRun.indexOf(":checkIsSemver SKIPPED")
        checkIsSemver.shouldBeGreaterThan(-1)
        dryRun.indexOf(":$PUBLISH_PLUGINS SKIPPED").shouldBeGreaterThan(checkIsSemver)
    }

    @Test
    fun `GIVEN gradlePortal disabled WHEN building THEN it is not enabled`() {
        val output: String = build("gradle-portal-disabled")
        output.shouldNotContain(GRADLE_PORTAL_ENABLED_LOG)
        output.shouldNotContain(PUBLISH_PLUGINS)
    }
}

private const val BASE_PATH: String = "config/publishing/gradle-portal"

private const val PUBLISH_PLUGINS: String = "publishPlugins"

private val GRADLE_PORTAL_ENABLED_LOG: String =
    lifecycle("gradlePortal") { "Feature 'gradlePortal' enabled on ':'" }

private fun build(sandbox: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            xdlSandbox("$BASE_PATH/$sandbox"),
            "tasks",
            "--all",
            "-Phubdle.logging.enabled=true",
        )
        .output
