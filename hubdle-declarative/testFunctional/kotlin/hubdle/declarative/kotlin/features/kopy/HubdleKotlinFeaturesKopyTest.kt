package hubdle.declarative.kotlin.features.kopy

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinFeaturesKopyTest {

    @Test
    fun `GIVEN kopy WHEN building THEN Kopy generates every function with auto visibility`() {
        val output: String = build(xdlSandbox("$BASE_PATH/kopy"), *COMPILER_PLUGIN_CLASSPATH)
        output.shouldContain(KOPY_ENABLED_LOG)
        output.shouldContain(kopyLog(functions = "copy,invoke", visibility = "auto"))
        output.shouldContain(KOPY_COMPILER_PLUGIN)
    }

    @Test
    fun `GIVEN kopy functions and visibility WHEN building THEN Kopy uses them`() {
        val output: String = build(xdlSandbox("$BASE_PATH/kopy-custom"), *COMPILER_PLUGIN_CLASSPATH)
        output.shouldContain(kopyLog(functions = "invoke", visibility = "internal"))
        output.shouldContain(KOPY_COMPILER_PLUGIN)
    }

    @Test
    fun `GIVEN kopy disabled WHEN building THEN the Kopy plugin is not applied`() {
        val output: String =
            build(xdlSandbox("$BASE_PATH/kopy-disabled"), *COMPILER_PLUGIN_CLASSPATH)
        output.shouldNotContain(KOPY_ENABLED_LOG)
        output.shouldNotContain(KOPY_COMPILER_PLUGIN)
    }

    @Test
    fun `GIVEN kopy and android library WHEN building THEN the Kopy plugin is applied`() {
        val output: String =
            build(xdlSandbox("$BASE_PATH/kopy-android-library"), *ANDROID_COMPILER_PLUGIN_CLASSPATH)
        output.shouldContain(kopyLog(functions = "copy,invoke", visibility = "auto"))
        output.shouldContain(KOPY_COMPILER_PLUGIN)
    }
}

private const val BASE_PATH: String = "kotlin/features/kopy"

private const val KOPY_COMPILER_PLUGIN: String = "com.javiersc.kotlin:kopy-compiler"

private val COMPILER_PLUGIN_CLASSPATH: Array<String> =
    arrayOf("dependencies", "--configuration", "kotlinCompilerPluginClasspathMain")

private val KOPY_ENABLED_LOG: String = lifecycle("kopy") { "Feature 'kopy' enabled on ':'" }

private fun kopyLog(functions: String, visibility: String): String =
    lifecycle("kopy") {
        "Project ':' generates the Kopy functions '$functions' with the visibility '$visibility'"
    }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output

private val ANDROID_COMPILER_PLUGIN_CLASSPATH: Array<String> =
    arrayOf("dependencies", "--configuration", "kotlinCompilerPluginClasspathDebug")
