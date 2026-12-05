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
import io.kotest.matchers.shouldBe
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.api.xdl.ConfigurationNode
import org.gradle.api.xdl.ReactionScope
import org.gradle.kotlin.dsl.named

internal class HubdleConfigDocumentationReadmeBadgesReactionTest : GradleProjectTest() {

    @Test
    fun `readme badges without coverage`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            group = "com.test.test-project"
            applyBadges("coverage" to false)

            val task: WriteReadmeBadgesTask = writeReadmeBadgesTask
            task.projectGroup.get().shouldBe("com.test.test-project")
            task.projectName.get().shouldBe("random-project")
            task.repoUrl.get().shouldBe("https://github.com/Username/test-project")
            task.projectKey.get().shouldBe("com.test.test-project:test-project")

            task.build()

            val kotlinVersion: String = task.kotlinVersion.get()
            readmeText.shouldBe(
                """
                ![Kotlin version](https://img.shields.io/badge/kotlin-$kotlinVersion-blueviolet?logo=kotlin&logoColor=white)
                [![MavenCentral](https://img.shields.io/maven-central/v/com.test.test-project/random-project?label=MavenCentral)](https://repo1.maven.org/maven2/com/test/test-project/random-project/)
                [![Snapshot](https://img.shields.io/nexus/s/com.test.test-project/random-project?server=https%3A%2F%2Foss.sonatype.org%2F&label=Snapshot)](https://oss.sonatype.org/content/repositories/snapshots/com/test/test-project/random-project/)

                [![Build](https://img.shields.io/github/actions/workflow/status/Username/test-project/build-kotlin.yaml?label=Build&logo=GitHub)](https://github.com/Username/test-project/tree/main)
                [![Quality](https://img.shields.io/sonar/quality_gate/com.test.test-project:test-project?label=Quality&logo=SonarCloud&logoColor=white&server=https%3A%2F%2Fsonarcloud.io)](https://sonarcloud.io/dashboard?id=com.test.test-project:test-project)
                [![Tech debt](https://img.shields.io/sonar/tech_debt/com.test.test-project:test-project?label=Tech%20debt&logo=SonarCloud&logoColor=white&server=https%3A%2F%2Fsonarcloud.io)](https://sonarcloud.io/dashboard?id=com.test.test-project:test-project)

                # Title

                Description

                """
                    .trimIndent()
            )
        }
    }

    @Test
    fun `readme badges without maven central and quality`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            group = "com.test.test-project"
            applyBadges("mavenCentral" to false, "quality" to false)

            val task: WriteReadmeBadgesTask = writeReadmeBadgesTask
            task.build()

            val kotlinVersion: String = task.kotlinVersion.get()
            readmeText.shouldBe(
                """
                ![Kotlin version](https://img.shields.io/badge/kotlin-$kotlinVersion-blueviolet?logo=kotlin&logoColor=white)
                [![Snapshot](https://img.shields.io/nexus/s/com.test.test-project/random-project?server=https%3A%2F%2Foss.sonatype.org%2F&label=Snapshot)](https://oss.sonatype.org/content/repositories/snapshots/com/test/test-project/random-project/)

                [![Build](https://img.shields.io/github/actions/workflow/status/Username/test-project/build-kotlin.yaml?label=Build&logo=GitHub)](https://github.com/Username/test-project/tree/main)
                [![Coverage](https://img.shields.io/sonar/coverage/com.test.test-project:test-project?label=Coverage&logo=SonarCloud&logoColor=white&server=https%3A%2F%2Fsonarcloud.io)](https://sonarcloud.io/dashboard?id=com.test.test-project:test-project)
                [![Tech debt](https://img.shields.io/sonar/tech_debt/com.test.test-project:test-project?label=Tech%20debt&logo=SonarCloud&logoColor=white&server=https%3A%2F%2Fsonarcloud.io)](https://sonarcloud.io/dashboard?id=com.test.test-project:test-project)

                # Title

                Description

                """
                    .trimIndent()
            )
        }
    }

    @Test
    fun `readme badges all disabled`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            applyBadges(
                "kotlin" to false,
                "mavenCentral" to false,
                "snapshots" to false,
                "build" to false,
                "coverage" to false,
                "quality" to false,
                "techDebt" to false,
            )

            writeReadmeBadgesTask.build()

            readmeText.shouldBe(
                """
                # Title

                Description

                """
                    .trimIndent()
            )
        }
    }

    @Test
    fun `readme badges only build`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            applyBadges(
                "kotlin" to false,
                "mavenCentral" to false,
                "snapshots" to false,
                "build" to true,
                "coverage" to false,
                "quality" to false,
                "techDebt" to false,
            )

            writeReadmeBadgesTask.build()

            readmeText.shouldBe(
                """
                [![Build](https://img.shields.io/github/actions/workflow/status/Username/test-project/build-kotlin.yaml?label=Build&logo=GitHub)](https://github.com/Username/test-project/tree/main)

                # Title

                Description

                """
                    .trimIndent()
            )
        }
    }

    @Test
    fun `readme badges are not registered when readme is disabled`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            val badges: HubdleConfigDocumentationReadmeBadges =
                HubdleConfigDocumentationReadmeBadges.from(badgesNode(), providers)

            HubdleConfigDocumentationReadmeBadgesReaction()
                .on(badges, this, scope(readmeEnabled = false))

            tasks.findByName(WriteReadmeBadgesTask.NAME).shouldBeNull()
        }
    }

    @Test
    fun `readme badges are not registered when hubdle is disabled`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            val badges: HubdleConfigDocumentationReadmeBadges =
                HubdleConfigDocumentationReadmeBadges.from(badgesNode("enabled" to true), providers)

            HubdleConfigDocumentationReadmeBadgesReaction()
                .on(badges, this, scope(hubdleEnabled = false))

            tasks.findByName(WriteReadmeBadgesTask.NAME).shouldBeNull()
        }
    }
}

private fun Project.applyBadges(vararg fields: Pair<String, Any?>) {
    val badges: HubdleConfigDocumentationReadmeBadges =
        HubdleConfigDocumentationReadmeBadges.from(badgesNode(*fields), providers)
    HubdleConfigDocumentationReadmeBadgesReaction().on(badges, this, scope())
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

private val Project.writeReadmeBadgesTask: WriteReadmeBadgesTask
    get() = tasks.named<WriteReadmeBadgesTask>(WriteReadmeBadgesTask.NAME).get()

private val Project.readmeText: String
    get() = projectDir.resolve("README.md").readText()

private const val SANDBOX_PATH: String = "badges/sandbox"
