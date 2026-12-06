package hubdle.declarative.config.documentation.readme.badges

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleConfigDocumentationReadmeBadgesTest {

    @Test
    fun `readme badges`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/readme-badges")
        build(projectDir, WRITE_README_BADGES).shouldContain(BADGES_ENABLED_LOG)
        val actual: String = projectDir.readme
        val kotlinVersion: String = actual.kotlinVersion
        projectDir
            .resolve("README.expect.md")
            .readText()
            .replace("{VERSION}", kotlinVersion)
            .shouldBe(actual)
    }

    @Test
    fun `readme badges with the pom scm url and the sonar project key`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/readme-badges-dsl")
        build(projectDir, WRITE_README_BADGES).shouldContain(BADGES_ENABLED_LOG)
        val actual: String = projectDir.readme
        projectDir
            .resolve("README.expect.md")
            .readText()
            .replace("{VERSION}", actual.kotlinVersion)
            .shouldBe(actual)
    }

    @Test
    fun `readme badges without maven central and quality`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/without-maven-central-and-quality")
        build(projectDir, WRITE_README_BADGES)
        val readme: String = projectDir.readme
        readme.shouldBe(
            """
            ![Kotlin version](https://img.shields.io/badge/kotlin-${readme.kotlinVersion}-blueviolet?logo=kotlin&logoColor=white)
            [![Snapshot](https://img.shields.io/nexus/s/com.javiersc.example/example-core?server=https%3A%2F%2Foss.sonatype.org%2F&label=Snapshot)](https://oss.sonatype.org/content/repositories/snapshots/com/javiersc/example/example-core/)

            [![Build](https://img.shields.io/github/actions/workflow/status/JavierSegoviaCordoba/example/build-kotlin.yaml?label=Build&logo=GitHub)](https://github.com/JavierSegoviaCordoba/example/tree/main)
            [![Coverage](https://img.shields.io/sonar/coverage/com.javiersc.example:sandbox-project?label=Coverage&logo=SonarCloud&logoColor=white&server=https%3A%2F%2Fsonarcloud.io)](https://sonarcloud.io/dashboard?id=com.javiersc.example:sandbox-project)
            [![Tech debt](https://img.shields.io/sonar/tech_debt/com.javiersc.example:sandbox-project?label=Tech%20debt&logo=SonarCloud&logoColor=white&server=https%3A%2F%2Fsonarcloud.io)](https://sonarcloud.io/dashboard?id=com.javiersc.example:sandbox-project)

            # Title

            Description

            """
                .trimIndent()
        )
    }

    @Test
    fun `readme badges all disabled`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/all-disabled")
        build(projectDir, WRITE_README_BADGES)
        projectDir.readme.shouldBe(
            """
            # Title

            Description

            """
                .trimIndent()
        )
    }

    @Test
    fun `readme badges only build`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/only-build")
        build(projectDir, WRITE_README_BADGES)
        projectDir.readme.shouldBe(
            """
            [![Build](https://img.shields.io/github/actions/workflow/status/JavierSegoviaCordoba/example/build-kotlin.yaml?label=Build&logo=GitHub)](https://github.com/JavierSegoviaCordoba/example/tree/main)

            # Title

            Description

            """
                .trimIndent()
        )
    }

    @Test
    fun `GIVEN badges disabled WHEN building THEN writeReadmeBadges is not registered`() {
        val output: String = build(xdlSandbox("$BASE_PATH/badges-disabled"), "tasks", "--all")
        output.shouldContain(lifecycle("readme") { "Feature 'readme' enabled on ':'" })
        output.shouldNotContain(BADGES_ENABLED_LOG)
        output.shouldNotContain(WRITE_README_BADGES)
    }
}

private const val BASE_PATH: String = "config/documentation/readme/badges"

private const val WRITE_README_BADGES: String = "writeReadmeBadges"

private val BADGES_ENABLED_LOG: String = lifecycle("badges") { "Feature 'badges' enabled on ':'" }

private val File.readme: String
    get() = resolve("README.md").readText()

private val String.kotlinVersion: String
    get() = lines().first().substringAfter("kotlin-").substringBefore("-blueviolet")

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
