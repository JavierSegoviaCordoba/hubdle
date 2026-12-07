package hubdle.declarative.kotlin.features.serialization

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinFeaturesSerializationTest {

    @Test
    fun `GIVEN serialization WHEN building THEN the plugin, core and JSON are applied`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/serialization")
        build(projectDir, "build").shouldContain(SERIALIZATION_ENABLED_LOG)
        projectDir.resolve(TEST_RESULT).isFile.shouldBeTrue()
        val dependencies: String = build(projectDir, *RUNTIME_CLASSPATH)
        dependencies.shouldContain("$SERIALIZATION_CORE:")
        dependencies.shouldContain("$SERIALIZATION_JSON:")
        dependencies.shouldNotContain(SERIALIZATION_CSV)
        dependencies.shouldNotContain(SERIALIZATION_FLF)
    }

    @Test
    fun `GIVEN csv and flf without json WHEN building THEN those formats are added`() {
        val dependencies: String =
            build(xdlSandbox("$BASE_PATH/serialization-formats"), *RUNTIME_CLASSPATH)
        dependencies.shouldContain("$SERIALIZATION_CORE:")
        dependencies.shouldContain("$SERIALIZATION_CSV:")
        dependencies.shouldContain("$SERIALIZATION_FLF:")
        dependencies.shouldNotContain(SERIALIZATION_JSON)
    }

    @Test
    fun `GIVEN serialization disabled WHEN building THEN serialization is not added`() {
        val output: String =
            build(xdlSandbox("$BASE_PATH/serialization-disabled"), *RUNTIME_CLASSPATH)
        output.shouldNotContain(SERIALIZATION_ENABLED_LOG)
        output.shouldNotContain(SERIALIZATION_CORE)
    }

    @Test
    fun `GIVEN serialization and android library WHEN building THEN core and JSON are applied`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/serialization-android-library")
        build(projectDir, "build").shouldContain(SERIALIZATION_ENABLED_LOG)
        projectDir.resolve(ANDROID_TEST_RESULT).isFile.shouldBeTrue()
        val dependencies: String = build(projectDir, *ANDROID_RUNTIME_CLASSPATH)
        dependencies.shouldContain("$SERIALIZATION_CORE:")
        dependencies.shouldContain("$SERIALIZATION_JSON:")
    }
}

private const val BASE_PATH: String = "kotlin/features/serialization"

private const val TEST_RESULT: String =
    "build/test-results/test/TEST-com.kotlin.jvm.KotlinJvmTest.xml"

private const val SERIALIZATION_CORE: String = "org.jetbrains.kotlinx:kotlinx-serialization-core"

private const val SERIALIZATION_JSON: String = "org.jetbrains.kotlinx:kotlinx-serialization-json"

private const val SERIALIZATION_CSV: String = "app.softwork:kotlinx-serialization-csv"

private const val SERIALIZATION_FLF: String = "app.softwork:kotlinx-serialization-flf"

private val RUNTIME_CLASSPATH: Array<String> =
    arrayOf("dependencies", "--configuration", "runtimeClasspath")

private val SERIALIZATION_ENABLED_LOG: String =
    lifecycle("serialization") { "Feature 'serialization' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output

private const val ANDROID_TEST_RESULT: String =
    "build/test-results/testDebugUnitTest/TEST-com.kotlin.jvm.KotlinJvmTest.xml"

private val ANDROID_RUNTIME_CLASSPATH: Array<String> =
    arrayOf("dependencies", "--configuration", "debugRuntimeClasspath")
