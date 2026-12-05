package hubdle.declarative.config.documentation

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentation
import hubdle.declarative.config.dsl.HubdleConfig
import hubdle.platform.dsl.Hubdle
import hubdle.platform.featureNode
import hubdle.platform.reactionScope
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import kotlin.test.Test

internal class HubdleConfigDocumentationReactionTest : GradleProjectTest() {

    @Test
    fun `documentation is enabled by default`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(featureNode(), providers)
            val config: HubdleConfig = HubdleConfig.from(featureNode(), providers)
            val documentation: HubdleConfigDocumentation =
                HubdleConfigDocumentation.from(featureNode(), providers)

            documentation.isEffectivelyEnabled(this, reactionScope(config, hubdle)).shouldBeTrue()
        }
    }

    @Test
    fun `documentation is disabled when it is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(featureNode(), providers)
            val config: HubdleConfig = HubdleConfig.from(featureNode(), providers)
            val documentation: HubdleConfigDocumentation =
                HubdleConfigDocumentation.from(featureNode("enabled" to false), providers)

            documentation.isEffectivelyEnabled(this, reactionScope(config, hubdle)).shouldBeFalse()
        }
    }

    @Test
    fun `documentation is disabled when hubdle is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(featureNode("enabled" to false), providers)
            val config: HubdleConfig = HubdleConfig.from(featureNode("enabled" to true), providers)
            val documentation: HubdleConfigDocumentation =
                HubdleConfigDocumentation.from(featureNode("enabled" to true), providers)

            documentation.isEffectivelyEnabled(this, reactionScope(config, hubdle)).shouldBeFalse()
        }
    }
}
