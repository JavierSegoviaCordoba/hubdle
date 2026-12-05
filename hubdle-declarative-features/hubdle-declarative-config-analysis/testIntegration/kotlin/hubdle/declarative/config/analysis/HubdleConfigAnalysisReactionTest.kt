package hubdle.declarative.config.analysis

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle.declarative.config.analysis.dsl.HubdleConfigAnalysis
import hubdle.declarative.config.dsl.HubdleConfig
import hubdle.platform.dsl.Hubdle
import hubdle.platform.featureNode
import hubdle.platform.reactionScope
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import kotlin.test.Test

internal class HubdleConfigAnalysisReactionTest : GradleProjectTest() {

    @Test
    fun `analysis is enabled by default`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(featureNode(), providers)
            val config: HubdleConfig = HubdleConfig.from(featureNode(), providers)
            val analysis: HubdleConfigAnalysis = HubdleConfigAnalysis.from(featureNode(), providers)

            analysis.isEffectivelyEnabled(this, reactionScope(config, hubdle)).shouldBeTrue()
        }
    }

    @Test
    fun `analysis is disabled when it is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(featureNode(), providers)
            val config: HubdleConfig = HubdleConfig.from(featureNode(), providers)
            val analysis: HubdleConfigAnalysis =
                HubdleConfigAnalysis.from(featureNode("enabled" to false), providers)

            analysis.isEffectivelyEnabled(this, reactionScope(config, hubdle)).shouldBeFalse()
        }
    }

    @Test
    fun `analysis is disabled when config is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(featureNode(), providers)
            val config: HubdleConfig = HubdleConfig.from(featureNode("enabled" to false), providers)
            val analysis: HubdleConfigAnalysis =
                HubdleConfigAnalysis.from(featureNode("enabled" to true), providers)

            analysis.isEffectivelyEnabled(this, reactionScope(config, hubdle)).shouldBeFalse()
        }
    }

    @Test
    fun `analysis is disabled when hubdle is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val hubdle: Hubdle = Hubdle.from(featureNode("enabled" to false), providers)
            val config: HubdleConfig = HubdleConfig.from(featureNode("enabled" to true), providers)
            val analysis: HubdleConfigAnalysis =
                HubdleConfigAnalysis.from(featureNode("enabled" to true), providers)

            analysis.isEffectivelyEnabled(this, reactionScope(config, hubdle)).shouldBeFalse()
        }
    }
}
