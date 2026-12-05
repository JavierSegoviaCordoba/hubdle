package hubdle.declarative.config.analysis.sonar

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle.declarative.config.analysis.dsl.HubdleConfigAnalysis
import hubdle.declarative.config.analysis.sonar.dsl.HubdleConfigAnalysisSonar
import hubdle.declarative.config.dsl.HubdleConfig
import hubdle.platform.dsl.Hubdle
import hubdle.platform.featureNode
import hubdle.platform.reactionScope
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.api.xdl.ConfigurationNode
import org.gradle.api.xdl.ReactionScope
import org.gradle.kotlin.dsl.the
import org.sonarqube.gradle.SonarExtension

internal class HubdleConfigAnalysisSonarReactionTest : GradleProjectTest() {

    @Test
    fun `sonar is applied when analysis is enabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val sonar: HubdleConfigAnalysisSonar =
                HubdleConfigAnalysisSonar.from(
                    sonarNode(
                        "organization" to "acme-org",
                        "projectKey" to "acme-key",
                        "projectName" to "acme-name",
                    ),
                    providers,
                )

            HubdleConfigAnalysisSonarReaction().on(sonar, this, scope(analysisEnabled = true))

            pluginManager.hasPlugin(SONARQUBE_PLUGIN_ID).shouldBeTrue()
            the<SonarExtension>().isSkipProject.shouldBeFalse()
        }
    }

    @Test
    fun `sonar is not applied when analysis is not enabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val sonar: HubdleConfigAnalysisSonar =
                HubdleConfigAnalysisSonar.from(sonarNode(), providers)

            HubdleConfigAnalysisSonarReaction().on(sonar, this, scope(analysisEnabled = false))

            pluginManager.hasPlugin(SONARQUBE_PLUGIN_ID).shouldBeFalse()
        }
    }

    @Test
    fun `sonar is not applied when it is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val sonar: HubdleConfigAnalysisSonar =
                HubdleConfigAnalysisSonar.from(sonarNode("enabled" to false), providers)

            HubdleConfigAnalysisSonarReaction().on(sonar, this, scope(analysisEnabled = true))

            pluginManager.hasPlugin(SONARQUBE_PLUGIN_ID).shouldBeFalse()
        }
    }

    @Test
    fun `sonar is not applied when hubdle is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val sonar: HubdleConfigAnalysisSonar =
                HubdleConfigAnalysisSonar.from(sonarNode("enabled" to true), providers)

            HubdleConfigAnalysisSonarReaction()
                .on(sonar, this, scope(analysisEnabled = true, hubdleEnabled = false))

            pluginManager.hasPlugin(SONARQUBE_PLUGIN_ID).shouldBeFalse()
        }
    }
}

private fun Project.scope(analysisEnabled: Boolean, hubdleEnabled: Boolean = true): ReactionScope {
    val hubdle: Hubdle = Hubdle.from(featureNode("enabled" to hubdleEnabled), providers)
    val config: HubdleConfig = HubdleConfig.from(featureNode(), providers)
    val analysis: HubdleConfigAnalysis =
        HubdleConfigAnalysis.from(featureNode("enabled" to analysisEnabled), providers)
    return reactionScope(analysis, config, hubdle)
}

private fun sonarNode(vararg fields: Pair<String, Any?>): ConfigurationNode =
    featureNode(
        "hostUrl" to "https://sonarcloud.io",
        "token" to "",
        "organization" to "",
        "projectKey" to "",
        "projectName" to "",
        *fields,
    )

private const val SONARQUBE_PLUGIN_ID: String = "org.sonarqube"
