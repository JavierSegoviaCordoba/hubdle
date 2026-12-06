package hubdle.declarative.kotlin.jvm

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.file.shouldExist
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldContainInOrder
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinJvmTest {

    @Test
    fun `GIVEN jvm WHEN building THEN the Hubdle source sets are compiled and tested`() {
        val projectDir: File = xdlSandbox("kotlin/jvm/source-sets")
        build(projectDir, "build").shouldContainInOrder(KOTLIN_ENABLED_LOG, JVM_ENABLED_LOG)
        val buildDir: File = projectDir.resolve("build")
        buildDir.resolve("classes/kotlin/main/com/kotlin/jvm/KotlinJvm.class").shouldExist()
        buildDir.resolve("classes/java/main/com/kotlin/jvm/JavaJvm.class").shouldExist()
        buildDir.resolve("classes/kotlin/test/com/kotlin/jvm/KotlinJvmTest.class").shouldExist()
        buildDir.resolve("resources/main/main.txt").shouldExist()
        buildDir.resolve("resources/test/test.txt").shouldExist()
        buildDir.resolve("test-results/test/TEST-com.kotlin.jvm.KotlinJvmTest.xml").shouldExist()
    }

    @Test
    fun `GIVEN source set dependencies WHEN building THEN they are added to the source sets`() {
        val projectDir: File = xdlSandbox("kotlin/jvm/dependencies")
        build(projectDir, "build")
        val buildDir: File = projectDir.resolve("build")
        buildDir.resolve("classes/kotlin/main/com/kotlin/jvm/Dependencies.class").shouldExist()
        buildDir.resolve("test-results/test/TEST-com.kotlin.jvm.DependenciesTest.xml").shouldExist()
        build(projectDir, "dependencies", "--configuration", "compileClasspath").apply {
            shouldContain("project :library")
            shouldContain("org.jetbrains.kotlin:kotlin-script-runtime")
            shouldContain("org.jetbrains.kotlin:kotlin-annotations-jvm")
            shouldNotContain("org.jetbrains.kotlin:kotlin-scripting-common")
            shouldNotContain("org.jetbrains.kotlin:kotlin-reflect")
        }
        build(projectDir, "dependencies", "--configuration", "runtimeClasspath").apply {
            shouldContain("project :library")
            shouldContain("org.jetbrains.kotlin:kotlin-script-runtime")
            shouldNotContain("org.jetbrains.kotlin:kotlin-annotations-jvm")
            shouldContain("org.jetbrains.kotlin:kotlin-scripting-common")
            shouldNotContain("org.jetbrains.kotlin:kotlin-reflect")
        }
        build(projectDir, "dependencies", "--configuration", "testCompileClasspath")
            .shouldContain("org.jetbrains.kotlin:kotlin-reflect")
    }

    @Test
    fun `GIVEN testFixtures WHEN building THEN the fixtures see main AND test sees the fixtures`() {
        val projectDir: File = xdlSandbox("kotlin/jvm/test-fixtures")
        build(projectDir, "build")
        val buildDir: File = projectDir.resolve("build")
        buildDir
            .resolve("classes/kotlin/testFixtures/com/kotlin/jvm/KotlinJvmFixture.class")
            .shouldExist()
        buildDir.resolve("test-results/test/TEST-com.kotlin.jvm.KotlinJvmTest.xml").shouldExist()
        build(projectDir, "dependencies", "--configuration", "testFixturesRuntimeClasspath")
            .shouldContain("org.jetbrains.kotlin:kotlin-reflect")
    }

    @Test
    fun `GIVEN jvm without testFixtures WHEN building THEN there are no fixtures`() {
        build(xdlSandbox("kotlin/jvm/source-sets"), "tasks", "--all")
            .shouldNotContain("compileTestFixturesKotlin")
    }

    @Test
    fun `GIVEN jvm disabled WHEN building THEN the Kotlin JVM plugin is not applied`() {
        val output: String = build(xdlSandbox("kotlin/jvm/jvm-disabled"), "tasks", "--all")
        output.shouldContain(KOTLIN_ENABLED_LOG)
        output.shouldNotContain(JVM_ENABLED_LOG)
        output.shouldNotContain("compileKotlin")
    }
}

private val KOTLIN_ENABLED_LOG: String = lifecycle("kotlin") { "Feature 'kotlin' enabled on ':'" }

private val JVM_ENABLED_LOG: String = lifecycle("jvm") { "Feature 'jvm' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
