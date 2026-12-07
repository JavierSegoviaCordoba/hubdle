package hubdle.declarative.kotlin.features.extended.stdlib

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinFeaturesExtendedStdlibTest {

    @Test
    fun `GIVEN jvm WHEN building THEN the extended stdlib is added by default`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/extended-stdlib")
        build(projectDir, "build").shouldContain(EXTENDED_STDLIB_ENABLED_LOG)
        val dependencies: String = build(projectDir, *TEST_RUNTIME_CLASSPATH)
        dependencies.shouldContain("$STDLIB:")
        dependencies.shouldContain("$TEST:")
        dependencies.shouldContain("$TEST-junit:")
        projectDir.resolve(TEST_RESULT).isFile.shouldBeTrue()
    }

    @Test
    fun `GIVEN JUnit Platform WHEN building THEN the JUnit 5 extended test is added`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/extended-stdlib-junit-platform")
        build(projectDir, "build").shouldContain(EXTENDED_STDLIB_ENABLED_LOG)
        build(projectDir, *TEST_RUNTIME_CLASSPATH).shouldContain("$TEST-junit5:")
        projectDir.resolve(TEST_RESULT).isFile.shouldBeTrue()
    }

    @Test
    fun `GIVEN extendedStdlib disabled WHEN building THEN the extended stdlib is not added`() {
        val output: String =
            build(xdlSandbox("$BASE_PATH/extended-stdlib-disabled"), *TEST_RUNTIME_CLASSPATH)
        output.shouldNotContain(EXTENDED_STDLIB_ENABLED_LOG)
        output.shouldNotContain(STDLIB)
        output.shouldNotContain(TEST)
    }

    @Test
    fun `GIVEN android library WHEN building THEN the extended stdlib is added by default`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/extended-stdlib-android-library")
        build(projectDir, "build").shouldContain(EXTENDED_STDLIB_ENABLED_LOG)
        val dependencies: String = build(projectDir, *ANDROID_TEST_RUNTIME_CLASSPATH)
        dependencies.shouldContain("$STDLIB:")
        dependencies.shouldContain("$TEST:")
        dependencies.shouldContain("$TEST-junit:")
        projectDir
            .resolve("build/test-results/testDebugUnitTest/TEST-com.kotlin.jvm.KotlinJvmTest.xml")
            .isFile
            .shouldBeTrue()
    }
}

private const val BASE_PATH: String = "kotlin/features/extended-stdlib"

private const val STDLIB: String = "com.javiersc.kotlin:kotlin-stdlib"

private const val TEST: String = "com.javiersc.kotlin:kotlin-test"

private const val TEST_RESULT: String =
    "build/test-results/test/TEST-com.kotlin.jvm.KotlinJvmTest.xml"

private val TEST_RUNTIME_CLASSPATH: Array<String> =
    arrayOf("dependencies", "--configuration", "testRuntimeClasspath")

private val EXTENDED_STDLIB_ENABLED_LOG: String =
    lifecycle("extendedStdlib") { "Feature 'extendedStdlib' enabled on ':'" }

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
