package hubdle.declarative.config.documentation.readme

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentation
import hubdle.declarative.config.documentation.readme.dsl.HubdleConfigDocumentationReadme
import hubdle.declarative.config.dsl.HubdleConfig
import hubdle.platform.dsl.Hubdle
import hubdle.platform.reactionScope
import hubdle.platform.xdlNode
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import kotlin.test.Test

internal class HubdleConfigDocumentationReadmeReactionTest : GradleProjectTest() {

    @Test
    fun `readme is enabled by default`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(xdlNode(), providers)
            val config: HubdleConfig = HubdleConfig.from(xdlNode(), providers)
            val documentation: HubdleConfigDocumentation =
                HubdleConfigDocumentation.from(xdlNode(), providers)
            val readme: HubdleConfigDocumentationReadme =
                HubdleConfigDocumentationReadme.from(xdlNode(), providers)

            readme.isEffectivelyEnabled(reactionScope(documentation, config, hubdle)).shouldBeTrue()
        }
    }

    @Test
    fun `readme is disabled when documentation is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(xdlNode(), providers)
            val config: HubdleConfig = HubdleConfig.from(xdlNode(), providers)
            val documentation: HubdleConfigDocumentation =
                HubdleConfigDocumentation.from(xdlNode("enabled" to false), providers)
            val readme: HubdleConfigDocumentationReadme =
                HubdleConfigDocumentationReadme.from(xdlNode("enabled" to true), providers)

            readme
                .isEffectivelyEnabled(reactionScope(documentation, config, hubdle))
                .shouldBeFalse()
        }
    }

    @Test
    fun `readme is disabled when hubdle is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(xdlNode("enabled" to false), providers)
            val config: HubdleConfig = HubdleConfig.from(xdlNode(), providers)
            val documentation: HubdleConfigDocumentation =
                HubdleConfigDocumentation.from(xdlNode(), providers)
            val readme: HubdleConfigDocumentationReadme =
                HubdleConfigDocumentationReadme.from(xdlNode("enabled" to true), providers)

            readme
                .isEffectivelyEnabled(reactionScope(documentation, config, hubdle))
                .shouldBeFalse()
        }
    }
}
