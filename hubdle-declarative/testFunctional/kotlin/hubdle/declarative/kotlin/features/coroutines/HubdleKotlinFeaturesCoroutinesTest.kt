package hubdle.declarative.kotlin.features.coroutines

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinFeaturesCoroutinesTest {

    @Test
    fun `GIVEN coroutines WHEN building THEN every source set uses coroutines`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/coroutines")
        build(projectDir, "build").shouldContain(COROUTINES_ENABLED_LOG)
        val dependencies: String = build(projectDir, *TEST_RUNTIME_CLASSPATH)
        dependencies.shouldContain("$COROUTINES_CORE:")
        dependencies.shouldContain("$COROUTINES_TEST:")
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
    fun `GIVEN coroutines disabled WHEN building THEN coroutines is not added`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/coroutines-disabled")
        val output: String = build(projectDir, *TEST_RUNTIME_CLASSPATH)
        output.shouldNotContain(COROUTINES_ENABLED_LOG)
        output.shouldNotContain(COROUTINES_CORE)
        output.shouldNotContain(COROUTINES_TEST)
    }

    @Test
    fun `GIVEN coroutines and android library WHEN building THEN main and test use coroutines`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/coroutines-android-library")
        build(projectDir, "build").shouldContain(COROUTINES_ENABLED_LOG)
        val dependencies: String = build(projectDir, *ANDROID_TEST_RUNTIME_CLASSPATH)
        dependencies.shouldContain("$COROUTINES_CORE:")
        dependencies.shouldContain("$COROUTINES_ANDROID:")
        dependencies.shouldContain("$COROUTINES_TEST:")
        projectDir
            .resolve("build/test-results/testDebugUnitTest/TEST-com.kotlin.jvm.KotlinJvmTest.xml")
            .isFile
            .shouldBeTrue()
    }
}

private const val BASE_PATH: String = "kotlin/features/coroutines"

private val TEST_RUNTIME_CLASSPATH: Array<String> =
    arrayOf("dependencies", "--configuration", "testRuntimeClasspath")

private const val COROUTINES_CORE: String = "org.jetbrains.kotlinx:kotlinx-coroutines-core"

private const val COROUTINES_TEST: String = "org.jetbrains.kotlinx:kotlinx-coroutines-test"

private val COROUTINES_ENABLED_LOG: String =
    lifecycle("coroutines") { "Feature 'coroutines' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output

private const val COROUTINES_ANDROID: String = "org.jetbrains.kotlinx:kotlinx-coroutines-android"

private val ANDROID_TEST_RUNTIME_CLASSPATH: Array<String> =
    arrayOf("dependencies", "--configuration", "debugUnitTestRuntimeClasspath")
