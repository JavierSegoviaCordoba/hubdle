package hubdle.declarative.config.documentation

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentation
import hubdle.declarative.config.dsl.HubdleConfig
import hubdle.platform.dsl.Hubdle
import hubdle.platform.reactionScope
import hubdle.platform.xdlNode
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import kotlin.test.Test

internal class HubdleConfigDocumentationReactionTest : GradleProjectTest() {

    @Test
    fun `documentation is enabled by default`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(xdlNode(), providers)
            val config: HubdleConfig = HubdleConfig.from(xdlNode(), providers)
            val documentation: HubdleConfigDocumentation =
                HubdleConfigDocumentation.from(xdlNode(), providers)

            documentation.isEffectivelyEnabled(reactionScope(config, hubdle)).shouldBeTrue()
        }
    }

    @Test
    fun `documentation is disabled when it is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(xdlNode(), providers)
            val config: HubdleConfig = HubdleConfig.from(xdlNode(), providers)
            val documentation: HubdleConfigDocumentation =
                HubdleConfigDocumentation.from(xdlNode("enabled" to false), providers)

            documentation.isEffectivelyEnabled(reactionScope(config, hubdle)).shouldBeFalse()
        }
    }

    @Test
    fun `documentation is disabled when hubdle is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(xdlNode("enabled" to false), providers)
            val config: HubdleConfig = HubdleConfig.from(xdlNode("enabled" to true), providers)
            val documentation: HubdleConfigDocumentation =
                HubdleConfigDocumentation.from(xdlNode("enabled" to true), providers)

            documentation.isEffectivelyEnabled(reactionScope(config, hubdle)).shouldBeFalse()
        }
    }
}
