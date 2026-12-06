package hubdle.declarative.gradle

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.file.shouldExist
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleGradlePluginTest {

    @Test
    fun `build and publish gradle plugin-1`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/plugin")
        val repository: File = projectDir.resolve("build/m2")
        build(projectDir, "build").apply {
            shouldContain(ENABLED_LOG)
            shouldContain(
                lifecycle(NAME) {
                    "Project ':' declares the Gradle plugin 'com.javiersc.sandbox' " +
                        "implemented by 'com.javiersc.sandbox.SandboxPlugin'"
                }
            )
            shouldContain(STRICTER_VALIDATION_LOG)
            shouldContain(EXTENDED_GRADLE_LOG)
            shouldContain("Task :validatePlugins")
        }
        build(projectDir, "publishToMavenLocal", "-Dmaven.repo.local=$repository")

        val pluginDir: File = repository.resolve("random/gradle/test/sandbox/9.8.3-alpha.4")
        pluginDir.resolve("sandbox-9.8.3-alpha.4.jar").shouldBeAFile()
        val pom: String = pluginDir.resolve("sandbox-9.8.3-alpha.4.pom").readText()
        pom.shouldContain("<name>Sandbox name</name>")
        pom.shouldContain("<artifactId>gradle-extensions</artifactId>")
        repository
            .resolve("com/javiersc/sandbox/com.javiersc.sandbox.gradle.plugin/9.8.3-alpha.4")
            .resolve("com.javiersc.sandbox.gradle.plugin-9.8.3-alpha.4.pom")
            .readText()
            .shouldContain("<artifactId>sandbox</artifactId>")
    }

    @Test
    fun `GIVEN testFunctional WHEN building THEN it configures the TestKit functional tests`() {
        xdlSandbox("$BASE_PATH/test-functional").shouldConfigureTestKitFunctionalTests()
    }

    @Test
    fun `GIVEN testFunctional written before gradle WHEN building THEN it configures the TestKit functional tests`() {
        xdlSandbox("$BASE_PATH/test-functional-kotlin-first")
            .shouldConfigureTestKitFunctionalTests()
    }

    @Test
    fun `GIVEN extendedGradle disabled WHEN building THEN the extended Gradle dependencies are not added`() {
        val output: String =
            build(
                xdlSandbox("$BASE_PATH/extended-gradle-disabled"),
                "dependencies",
                "--configuration",
                "testRuntimeClasspath",
            )
        output.shouldContain(ENABLED_LOG)
        output.shouldNotContain(EXTENDED_GRADLE_LOG)
        output.shouldNotContain("gradle-test-extensions")
    }

    @Test
    fun `GIVEN plugin disabled WHEN building THEN the Gradle plugin is not configured`() {
        build(xdlSandbox("$BASE_PATH/plugin-disabled"), "tasks", "--all").apply {
            shouldNotContain(ENABLED_LOG)
            shouldNotContain("validatePlugins")
            shouldNotContain("installForFunctionalTest")
        }
    }
}

private const val BASE_PATH: String = "gradle/plugin"

private const val NAME: String = "plugin"

private val ENABLED_LOG: String = lifecycle(NAME) { "Feature '$NAME' enabled on ':'" }

private val STRICTER_VALIDATION_LOG: String =
    lifecycle(NAME) { "Project ':' validates the plugins with the stricter validation" }

private val EXTENDED_GRADLE_LOG: String =
    lifecycle(NAME) { "Project ':' uses the extended Gradle dependencies" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output

private fun File.shouldConfigureTestKitFunctionalTests() {
    build(this, "tasks", "--all").apply {
        shouldContain("compileFunctionalTestKotlin")
        shouldNotContain("compileTestFunctionalKotlin")
        shouldContain("installForFunctionalTest")
    }
    build(this, "functionalTest").shouldContain("Task :installForFunctionalTest")
    resolve("build/test-results/functionalTest")
        .resolve("TEST-com.example.testkit.ExampleFunctionalTest.xml")
        .shouldExist()
}
