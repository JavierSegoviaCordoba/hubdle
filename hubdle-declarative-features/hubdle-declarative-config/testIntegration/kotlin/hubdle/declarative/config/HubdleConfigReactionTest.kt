package hubdle.declarative.config

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle.declarative.config.dsl.HubdleConfig
import hubdle.platform.dsl.Hubdle
import hubdle.platform.reactionScope
import hubdle.platform.xdlNode
import io.kotest.matchers.shouldBe
import kotlin.test.Test

internal class HubdleConfigReactionTest : GradleProjectTest() {

    @Test
    fun `config sets the group`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(xdlNode(), providers)
            val config: HubdleConfig = HubdleConfig.from(xdlNode("group" to "foo-some"), providers)

            HubdleConfigReaction().on(config, this, reactionScope(hubdle))

            group.toString().shouldBe("foo-some")
        }
    }

    @Test
    fun `config sets the group from the Gradle property`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(xdlNode(), providers)
            val config: HubdleConfig = HubdleConfig.from(xdlNode(), providers)

            HubdleConfigReaction().on(config, this, reactionScope(hubdle))

            group.toString().shouldBe("com.test.test-project")
        }
    }

    @Test
    fun `config group has priority over the Gradle property`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(xdlNode(), providers)
            val config: HubdleConfig = HubdleConfig.from(xdlNode("group" to "foo-some"), providers)

            HubdleConfigReaction().on(config, this, reactionScope(hubdle))

            group.toString().shouldBe("foo-some")
        }
    }

    @Test
    fun `config is not applied when it is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(xdlNode(), providers)
            val config: HubdleConfig =
                HubdleConfig.from(xdlNode("enabled" to false, "group" to "foo-some"), providers)

            HubdleConfigReaction().on(config, this, reactionScope(hubdle))

            group.toString().shouldBe("")
        }
    }

    @Test
    fun `config is not applied when hubdle is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(xdlNode("enabled" to false), providers)
            val config: HubdleConfig =
                HubdleConfig.from(xdlNode("enabled" to true, "group" to "foo-some"), providers)

            HubdleConfigReaction().on(config, this, reactionScope(hubdle))

            group.toString().shouldBe("")
        }
    }
}

private const val SANDBOX_PATH: String = "config/sandbox"
