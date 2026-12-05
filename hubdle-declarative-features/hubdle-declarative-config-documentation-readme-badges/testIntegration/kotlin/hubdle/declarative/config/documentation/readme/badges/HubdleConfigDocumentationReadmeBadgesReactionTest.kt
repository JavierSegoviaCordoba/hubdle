package hubdle.declarative.config.documentation.readme.badges

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentation
import hubdle.declarative.config.documentation.readme.badges.dsl.HubdleConfigDocumentationReadmeBadges
import hubdle.declarative.config.documentation.readme.dsl.HubdleConfigDocumentationReadme
import hubdle.declarative.config.dsl.HubdleConfig
import hubdle.platform.dsl.Hubdle
import hubdle.platform.featureNode
import hubdle.platform.reactionScope
import io.kotest.matchers.nulls.shouldBeNull
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.api.xdl.ConfigurationNode
import org.gradle.api.xdl.ReactionScope

internal class HubdleConfigDocumentationReadmeBadgesReactionTest : GradleProjectTest() {

    @Test
    fun `readme badges are not registered when readme is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val badges: HubdleConfigDocumentationReadmeBadges =
                HubdleConfigDocumentationReadmeBadges.from(badgesNode(), providers)

            HubdleConfigDocumentationReadmeBadgesReaction()
                .on(badges, this, scope(readmeEnabled = false))

            tasks.findByName(WriteReadmeBadgesTask.NAME).shouldBeNull()
        }
    }

    @Test
    fun `readme badges are not registered when hubdle is disabled`() {
        gradleProjectTest(name = "sandbox-project") {
            val badges: HubdleConfigDocumentationReadmeBadges =
                HubdleConfigDocumentationReadmeBadges.from(badgesNode("enabled" to true), providers)

            HubdleConfigDocumentationReadmeBadgesReaction()
                .on(badges, this, scope(hubdleEnabled = false))

            tasks.findByName(WriteReadmeBadgesTask.NAME).shouldBeNull()
        }
    }
}

private fun badgesNode(vararg fields: Pair<String, Any?>): ConfigurationNode =
    featureNode(
        "kotlin" to true,
        "mavenCentral" to true,
        "snapshots" to true,
        "build" to true,
        "coverage" to true,
        "quality" to true,
        "techDebt" to true,
        *fields,
    )

private fun Project.scope(
    readmeEnabled: Boolean = true,
    hubdleEnabled: Boolean = true,
): ReactionScope {
    val hubdle: Hubdle = Hubdle.from(featureNode("enabled" to hubdleEnabled), providers)
    val config: HubdleConfig = HubdleConfig.from(featureNode(), providers)
    val documentation: HubdleConfigDocumentation =
        HubdleConfigDocumentation.from(featureNode(), providers)
    val readme: HubdleConfigDocumentationReadme =
        HubdleConfigDocumentationReadme.from(featureNode("enabled" to readmeEnabled), providers)
    return reactionScope(readme, documentation, config, hubdle)
}
