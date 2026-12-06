package hubdle.declarative.kotlin.features.kotest

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinFeaturesKotestTest {

    @Test
    fun `GIVEN kotest WHEN building THEN every test source set uses Kotest`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/kotest")
        build(projectDir, "build").shouldContain(KOTEST_ENABLED_LOG)
        val dependencies: String = build(projectDir, *TEST_RUNTIME_CLASSPATH)
        dependencies.shouldContain("$KOTEST_ASSERTIONS:")
        projectDir
            .resolve("build/test-results")
            .walkTopDown()
            .filter { file: File -> file.extension == "xml" }
            .map(File::getName)
            .toList()
            .joinToString()
            .apply {
                shouldContain("TEST-com.kotlin.jvm.KotlinJvmTest.xml")
                shouldContain("TEST-com.kotlin.jvm.KotlinJvmFunctionalTest.xml")
                shouldContain("TEST-com.kotlin.jvm.KotlinJvmIntegrationTest.xml")
            }
    }

    @Test
    fun `GIVEN kotest disabled WHEN building THEN Kotest is not added`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/kotest-disabled")
        val output: String = build(projectDir, *TEST_RUNTIME_CLASSPATH)
        output.shouldNotContain(KOTEST_ENABLED_LOG)
        output.shouldNotContain(KOTEST_ASSERTIONS)
    }

    @Test
    fun `GIVEN kotest and android library WHEN building THEN the test source set uses Kotest`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/kotest-android-library")
        build(projectDir, "build").shouldContain(KOTEST_ENABLED_LOG)
        build(projectDir, *ANDROID_TEST_RUNTIME_CLASSPATH).shouldContain("$KOTEST_ASSERTIONS:")
        projectDir
            .resolve("build/test-results/testDebugUnitTest/TEST-com.kotlin.jvm.KotlinJvmTest.xml")
            .isFile
            .shouldBeTrue()
    }
}

private const val BASE_PATH: String = "kotlin/features/kotest"

private val TEST_RUNTIME_CLASSPATH: Array<String> =
    arrayOf("dependencies", "--configuration", "testRuntimeClasspath")

private const val KOTEST_ASSERTIONS: String = "io.kotest:kotest-assertions-core"

private val KOTEST_ENABLED_LOG: String = lifecycle("kotest") { "Feature 'kotest' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output

private val ANDROID_TEST_RUNTIME_CLASSPATH: Array<String> =
    arrayOf("dependencies", "--configuration", "debugUnitTestRuntimeClasspath")
