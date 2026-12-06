package hubdle.declarative.kotlin.compiler.devkit

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinCompilerLibraryTest {

    @Test
    fun `GIVEN ideaVersions WHEN assembling THEN it compiles against the Kotlin and the IDE compilers`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/compiler-library-ide")
        val output: String = build(projectDir, "assemble")
        output.shouldContain(lifecycle(NAME) { "Feature '$NAME' enabled on ':'" })
        projectDir
            .resolve("build")
            .walkTopDown()
            .filter { file: File -> file.name == "NamesKt.class" }
            .toList()
            .shouldNotBeEmpty()
        IDE_COMPILE_TASK_REGEX.findAll(output).toList().shouldNotBeEmpty()
    }

    @Test
    fun `GIVEN compilerLibrary WHEN configuring THEN the DevKit source sets use the Hubdle layout`() {
        val output: String = build(xdlSandbox("$BASE_PATH/compiler-library"), "tasks")
        for ((sourceSet: String, directory: String) in SOURCE_SET_DIRECTORIES) {
            output.shouldContain(sourceSetLog(sourceSet, directory))
        }
        output.shouldNotContain("source set 'k250Main'")
        output.shouldNotContain("source set 'k250Test'")
        output.shouldNotContain("source set 'k250GenerateTests'")
        output.shouldNotContain("source set 'entryPoint'")
    }

    @Test
    fun `GIVEN no DevKit settings plugin WHEN configuring THEN the build fails`() {
        GradleBuilder.buildAndFail(
                xdlGradleVersion,
                xdlSandbox("$BASE_PATH/compiler-library-no-settings-plugin"),
                "tasks",
            )
            .output
            .shouldContain("The Kotlin Compiler Plugin DevKit needs its settings plugin")
    }

    @Test
    fun `GIVEN cliVersions without min WHEN configuring THEN the build fails`() {
        GradleBuilder.buildAndFail(
                xdlGradleVersion,
                xdlSandbox("$BASE_PATH/compiler-library-cli-max-version"),
                "tasks",
            )
            .output
            .shouldContain("missing required property 'min' on 'HubdleKotlinCompilerCliVersions'")
    }
}

private const val BASE_PATH: String = "kotlin/compiler/devkit"

private const val NAME: String = "compilerLibrary"

private const val LOGGING_ENABLED: String = "-Phubdle.logging.enabled=true"

private val IDE_COMPILE_TASK_REGEX: Regex = Regex("""Task :compileKotlinK\d+_ij263_\d+""")

private val SOURCE_SET_DIRECTORIES: Map<String, String> =
    mapOf(
        "commonMain" to "common/main",
        "commonTestFixtures" to "common/testFixtures",
        "commonTest" to "common/test",
        "cliMain" to "cli/main",
        "jsTest" to "js/test",
        "generateTests" to "common/generateTests",
        "generateTestsCli" to "cli/generateTests",
    )

private fun sourceSetLog(sourceSet: String, directory: String): String =
    lifecycle(NAME) { "Project ':' maps the source set '$sourceSet' to '$directory'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(xdlGradleVersion, projectDir, *arguments, LOGGING_ENABLED).output
