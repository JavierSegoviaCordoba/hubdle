package hubdle.declarative.kotlin.features.molecule

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinFeaturesMoleculeTest {

    @Test
    fun `GIVEN molecule WHEN testing THEN the molecule states are emitted`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/molecule")
        build(projectDir, "build").shouldContain(MOLECULE_ENABLED_LOG)
        projectDir.resolve(TEST_RESULT).isFile.shouldBeTrue()
        build(projectDir, *RUNTIME_CLASSPATH).shouldContain("$MOLECULE_RUNTIME:")
    }

    @Test
    fun `GIVEN molecule disabled WHEN building THEN molecule is not added`() {
        val output: String = build(xdlSandbox("$BASE_PATH/molecule-disabled"), *RUNTIME_CLASSPATH)
        output.shouldNotContain(MOLECULE_ENABLED_LOG)
        output.shouldNotContain(MOLECULE_RUNTIME)
    }

    @Test
    fun `GIVEN molecule and android library WHEN building THEN molecule is added`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/molecule-android-library")
        build(projectDir, "assembleDebug", "compileDebugUnitTestKotlin")
            .shouldContain(MOLECULE_ENABLED_LOG)
        build(projectDir, *ANDROID_RUNTIME_CLASSPATH).shouldContain("$MOLECULE_RUNTIME:")
    }
}

private const val BASE_PATH: String = "kotlin/features/molecule"

private const val MOLECULE_RUNTIME: String = "app.cash.molecule:molecule-runtime"

private const val TEST_RESULT: String =
    "build/test-results/test/TEST-com.kotlin.jvm.MoleculeTest.xml"

private val RUNTIME_CLASSPATH: Array<String> =
    arrayOf("dependencies", "--configuration", "runtimeClasspath")

private val MOLECULE_ENABLED_LOG: String =
    lifecycle("molecule") { "Feature 'molecule' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output

private val ANDROID_RUNTIME_CLASSPATH: Array<String> =
    arrayOf("dependencies", "--configuration", "debugRuntimeClasspath")
