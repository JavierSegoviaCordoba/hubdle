package hubdle.declarative.config.publishing.maven

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleConfigPublishingMavenTest {

    @Test
    fun `publish normal 1`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/normal")
        val output: String = build(projectDir, PUBLISH_TO_MAVEN_LOCAL, projectDir.mavenRepoLocal)
        output.shouldContain(MAVEN_ENABLED_LOG)
        val pom: File = projectDir.resolve("build/m2").pom(NORMAL_VERSION)
        pom.shouldBeAFile()
        pom.readText().shouldContainPom()
    }

    @Test
    fun `publish snapshot 1`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/snapshot")
        build(projectDir, PUBLISH_TO_MAVEN_LOCAL, projectDir.mavenRepoLocal)
        projectDir.resolve("build/m2").pom(SNAPSHOT_VERSION).shouldBeAFile()
    }

    @Test
    fun `GIVEN a non semantic version WHEN publishing THEN it fails`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/insignificant")
        GradleBuilder.buildAndFail(
                xdlGradleVersion,
                projectDir,
                PUBLISH_TO_MAVEN_LOCAL,
                projectDir.mavenRepoLocal,
            )
            .output
            .shouldContain("Only semantic versions can be published (current: $NON_SEMVER_VERSION)")
    }

    @Test
    fun `GIVEN a non semantic version WHEN publishing with the nonSemver property THEN it works`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/insignificant")
        build(projectDir, PUBLISH_TO_MAVEN_LOCAL, projectDir.mavenRepoLocal, NON_SEMVER)
        projectDir.resolve("build/m2").pom(NON_SEMVER_VERSION).shouldBeAFile()
    }

    @Test
    fun `GIVEN publishNonSemver WHEN publishing a non semantic version THEN it works`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/publish-non-semver")
        build(projectDir, PUBLISH_TO_MAVEN_LOCAL, projectDir.mavenRepoLocal)
        projectDir.resolve("build/m2").pom(NON_SEMVER_VERSION).shouldBeAFile()
    }

    @Test
    fun `publish conditional 1`() {
        val output: String = build(xdlSandbox("$BASE_PATH/conditional"), "tasks", "--all")
        output.shouldContain("one:$PUBLISH_TO_MAVEN_LOCAL")
        output.shouldNotContain("two:$PUBLISH_TO_MAVEN_LOCAL")
    }

    @Test
    fun `publish maven-local-build-test 1`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/maven-local-build-test")
        val output: String = build(projectDir, "publishToMavenLocalBuildTest")
        output.shouldContain(MAVEN_ENABLED_LOG)
        output.shouldContain(":publishAllPublicationsToMavenLocalBuildTestRepository")
        projectDir
            .resolve("build/mavenLocalBuildTest/repository")
            .pom(NORMAL_VERSION)
            .shouldBeAFile()
    }

    @Test
    fun `GIVEN maven disabled WHEN building THEN maven publishing is not applied`() {
        val output: String = build(xdlSandbox("$BASE_PATH/maven-disabled"), "tasks", "--all")
        output.shouldContain(PUBLISHING_ENABLED_LOG)
        output.shouldNotContain(MAVEN_ENABLED_LOG)
        output.shouldNotContain(PUBLISH_TO_MAVEN_LOCAL)
    }

    @Test
    fun `GIVEN publishing disabled WHEN building THEN maven publishing is not applied`() {
        val output: String = build(xdlSandbox("$BASE_PATH/publishing-disabled"), "tasks", "--all")
        output.shouldNotContain(PUBLISHING_ENABLED_LOG)
        output.shouldNotContain(PUBLISH_TO_MAVEN_LOCAL)
        output.shouldNotContain("checkIsSemver")
    }
}

private const val BASE_PATH: String = "config/publishing/maven"

private const val PUBLISH_TO_MAVEN_LOCAL: String = "publishToMavenLocal"

private const val NON_SEMVER: String = "-Ppublishing.nonSemver=true"

private const val NORMAL_VERSION: String = "9.8.3-alpha.4"

private const val SNAPSHOT_VERSION: String = "3.6.7-SNAPSHOT"

private const val NON_SEMVER_VERSION: String = "0.1.0.0+975a59e"

private val PUBLISHING_ENABLED_LOG: String =
    lifecycle("publishing") { "Feature 'publishing' enabled on ':'" }

private val MAVEN_ENABLED_LOG: String = lifecycle("maven") { "Feature 'maven' enabled on ':'" }

private val File.mavenRepoLocal: String
    get() = "-Dmaven.repo.local=${resolve("build/m2").absolutePath}"

private fun File.pom(version: String): File =
    resolve("com/kotlin/jvm/sandbox-project/$version/sandbox-project-$version.pom")

private fun String.shouldContainPom() {
    shouldContain("<groupId>com.kotlin.jvm</groupId>")
    shouldContain("<artifactId>sandbox-project</artifactId>")
    shouldContain("<name>Sandbox name</name>")
    shouldContain("<description>Sandbox description</description>")
    shouldContain("<url>https://github.com/JavierSegoviaCordoba/sandbox-project</url>")
    shouldContain("<name>The Apache License, Version 2.0</name>")
    shouldContain("<id>JavierSegoviaCordoba</id>")
    shouldContain("<email>javier@segoviacordoba.com</email>")
    shouldContain(
        "<connection>scm:git:git@github.com:JavierSegoviaCordoba/sandbox-project.git</connection>"
    )
}

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
