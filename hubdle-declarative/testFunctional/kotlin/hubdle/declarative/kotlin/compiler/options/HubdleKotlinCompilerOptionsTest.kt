package hubdle.declarative.kotlin.compiler.options

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinCompilerOptionsTest {

    @Test
    fun `GIVEN apiVersion and languageVersion WHEN building THEN compileKotlin uses them`() {
        val output: String = build(xdlSandbox("$BASE_PATH/compiler-options"), "build")
        output.shouldContain(COMPILER_OPTIONS_ENABLED_LOG)
        output.shouldContain(
            lifecycle("compilerOptions") {
                "Task ':compileKotlin' uses the Kotlin API version '2.2'"
            }
        )
        output.shouldContain(
            lifecycle("compilerOptions") {
                "Task ':compileKotlin' uses the Kotlin language version '2.3'"
            }
        )
    }

    @Test
    fun `GIVEN apiVersion greater than languageVersion WHEN building THEN compileKotlin fails`() {
        val output: String = buildAndFail(xdlSandbox("$BASE_PATH/api-version"), "build")
        output.shouldContain("-api-version (2.4) cannot be greater than -language-version (2.3)")
    }

    @Test
    fun `GIVEN an unsupported languageVersion WHEN building THEN compileKotlin fails`() {
        val output: String = buildAndFail(xdlSandbox("$BASE_PATH/language-version"), "build")
        output.shouldContain("Language version 2.1 is no longer supported")
    }

    @Test
    fun `GIVEN compilerOptions disabled WHEN building THEN the Kotlin versions are not changed`() {
        val output: String = build(xdlSandbox("$BASE_PATH/compiler-options-disabled"), "build")
        output.shouldNotContain(COMPILER_OPTIONS_ENABLED_LOG)
        output.shouldNotContain("uses the Kotlin language version")
    }
}

private const val BASE_PATH: String = "kotlin/compiler-options"

private const val LOGGING_ENABLED: String = "-Phubdle.logging.enabled=true"

private val COMPILER_OPTIONS_ENABLED_LOG: String =
    lifecycle("compilerOptions") { "Feature 'compilerOptions' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(xdlGradleVersion, projectDir, *arguments, LOGGING_ENABLED).output

private fun buildAndFail(projectDir: File, vararg arguments: String): String =
    GradleBuilder.buildAndFail(xdlGradleVersion, projectDir, *arguments, LOGGING_ENABLED).output
