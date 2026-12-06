package hubdle.declarative.config

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldContainInOrder
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

internal class HubdleConfigTest {

    @Test
    fun `GIVEN a config group WHEN building THEN the group is set`() {
        build("config/group")
            .shouldContainInOrder(
                HUBDLE_ENABLED_LOG,
                CONFIG_ENABLED_LOG,
                lifecycle("config") { "Project ':' has changed the group to 'foo-some'" },
                "group: foo-some",
            )
    }

    @Test
    fun `GIVEN the project group property WHEN building THEN the group is set`() {
        build("config/properties").shouldContain("group: com.javiersc.gradle")
    }

    @Test
    fun `GIVEN a config group AND the project group property WHEN building THEN the config group wins`() {
        build("config/group-and-properties").shouldContain("group: foo-some")
    }

    @Test
    fun `GIVEN config disabled WHEN building THEN config is not applied`() {
        val output: String = build("config/config-disabled")
        output.shouldContain(HUBDLE_ENABLED_LOG)
        output.shouldNotContain(CONFIG_ENABLED_LOG)
        output.shouldNotContain("group: foo-some")
    }

    @Test
    fun `GIVEN hubdle disabled WHEN building THEN config is not applied`() {
        val output: String = build("config/hubdle-disabled")
        output.shouldNotContain(HUBDLE_ENABLED_LOG)
        output.shouldNotContain(CONFIG_ENABLED_LOG)
        output.shouldNotContain("group: foo-some")
    }
}

private val HUBDLE_ENABLED_LOG: String = lifecycle("hubdle") { "Feature 'hubdle' enabled on ':'" }

private val CONFIG_ENABLED_LOG: String = lifecycle("config") { "Feature 'config' enabled on ':'" }

private fun build(sandboxPath: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            xdlSandbox(sandboxPath),
            "properties",
            "-Phubdle.logging.enabled=true",
        )
        .output
