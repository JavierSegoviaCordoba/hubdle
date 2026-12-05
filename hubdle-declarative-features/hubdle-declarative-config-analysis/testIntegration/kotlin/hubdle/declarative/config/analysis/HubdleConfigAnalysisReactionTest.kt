package hubdle.declarative.config.analysis

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle.declarative.config.analysis.dsl.HubdleConfigAnalysis
import hubdle.declarative.config.dsl.HubdleConfig
import hubdle.platform.dsl.Hubdle
import hubdle.platform.reactionScope
import hubdle.platform.xdlNode
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import kotlin.test.Test

internal class HubdleConfigAnalysisReactionTest : GradleProjectTest() {

    @Test
    fun `analysis is disabled by default`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(xdlNode(), providers)
            val config: HubdleConfig = HubdleConfig.from(xdlNode(), providers)
            val analysis: HubdleConfigAnalysis = HubdleConfigAnalysis.from(xdlNode(), providers)

            analysis.isEffectivelyEnabled(reactionScope(config, hubdle)).shouldBeFalse()
        }
    }

    @Test
    fun `analysis is enabled when it is enabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(xdlNode(), providers)
            val config: HubdleConfig = HubdleConfig.from(xdlNode(), providers)
            val analysis: HubdleConfigAnalysis =
                HubdleConfigAnalysis.from(xdlNode("enabled" to true), providers)

            analysis.isEffectivelyEnabled(reactionScope(config, hubdle)).shouldBeTrue()
        }
    }

    @Test
    fun `analysis is disabled when config is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(xdlNode(), providers)
            val config: HubdleConfig = HubdleConfig.from(xdlNode("enabled" to false), providers)
            val analysis: HubdleConfigAnalysis =
                HubdleConfigAnalysis.from(xdlNode("enabled" to true), providers)

            analysis.isEffectivelyEnabled(reactionScope(config, hubdle)).shouldBeFalse()
        }
    }

    @Test
    fun `analysis is disabled when hubdle is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(xdlNode("enabled" to false), providers)
            val config: HubdleConfig = HubdleConfig.from(xdlNode("enabled" to true), providers)
            val analysis: HubdleConfigAnalysis =
                HubdleConfigAnalysis.from(xdlNode("enabled" to true), providers)

            analysis.isEffectivelyEnabled(reactionScope(config, hubdle)).shouldBeFalse()
        }
    }
}
