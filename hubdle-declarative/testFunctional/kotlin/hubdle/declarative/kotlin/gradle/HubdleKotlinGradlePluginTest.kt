package hubdle.declarative.kotlin.gradle

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.file.shouldExist
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.DataInputStream
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinGradlePluginTest {

    @Test
    fun `build and publish gradle plugin-1`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/gradle-plugin")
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
        val projectDir: File = xdlSandbox("$BASE_PATH/test-functional")
        build(projectDir, "tasks", "--all").apply {
            shouldContain(TEST_KIT_LOG)
            shouldContain("compileFunctionalTestKotlin")
            shouldNotContain("compileTestFunctionalKotlin")
            shouldContain("installForFunctionalTest")
        }
        build(projectDir, "functionalTest").shouldContain("Task :installForFunctionalTest")
        projectDir
            .resolve("build/test-results/functionalTest")
            .resolve("TEST-com.example.testkit.ExampleFunctionalTest.xml")
            .shouldExist()
    }

    @Test
    fun `GIVEN gradlePlugin WHEN building THEN the config, Kotlin and JVM features apply`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/gradle-plugin-features")
        build(projectDir, "build").apply {
            shouldContain(ENABLED_LOG)
            shouldContain(lifecycle("testing") { "Feature 'testing' enabled on ':'" })
            shouldContain(lifecycle("coroutines") { "Feature 'coroutines' enabled on ':'" })
            shouldContain(lifecycle("features") { "Feature 'features' enabled on ':'" })
            shouldContain(lifecycle("features") { "Project ':' targets the JVM version '21'" })
        }
        projectDir
            .resolve("build/classes/kotlin/main/com/example/features/ExamplePlugin.class")
            .majorVersion
            .shouldBe(JAVA_21)
        build(projectDir, "dependencies", "--configuration", "functionalTestRuntimeClasspath")
            .shouldContain("org.jetbrains.kotlinx:kotlinx-coroutines-test")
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
    fun `GIVEN gradlePlugin disabled WHEN building THEN the Gradle plugin is not configured`() {
        build(xdlSandbox("$BASE_PATH/gradle-plugin-disabled"), "tasks", "--all").apply {
            shouldNotContain(ENABLED_LOG)
            shouldNotContain("compileKotlin")
            shouldNotContain("validatePlugins")
            shouldNotContain("installForFunctionalTest")
        }
    }
}

private const val BASE_PATH: String = "kotlin/gradle/plugin"

private const val NAME: String = "gradlePlugin"

private const val JAVA_21: Int = 65

private val ENABLED_LOG: String = lifecycle(NAME) { "Feature '$NAME' enabled on ':'" }

private val STRICTER_VALIDATION_LOG: String =
    lifecycle(NAME) { "Project ':' validates the plugins with the stricter validation" }

private val EXTENDED_GRADLE_LOG: String =
    lifecycle(NAME) { "Project ':' uses the extended Gradle dependencies" }

private val TEST_KIT_LOG: String =
    lifecycle(NAME) { "Project ':' runs the functional tests in 'testFunctional' with TestKit" }

private val File.majorVersion: Int
    get() =
        DataInputStream(inputStream()).use { input: DataInputStream ->
            input.readInt()
            input.readUnsignedShort()
            input.readUnsignedShort()
        }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
