package hubdle.declarative.config.binary.compatibility.validator

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.file.shouldBeADirectory
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldContainInOrder
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleConfigBinaryCompatibilityValidatorTest {

    @Test
    fun `GIVEN binaryCompatibilityValidator WHEN dumping the API THEN every project is dumped`() {
        val projectDir: File = xdlSandbox(SANDBOX)
        build(projectDir, "dumpApi").shouldContain(BINARY_COMPATIBILITY_VALIDATOR_ENABLED_LOG)
        val rootApiDir: File = projectDir.resolve("api")
        rootApiDir.shouldBeADirectory()
        val rootApiFile: File = rootApiDir.resolve("binary-compatibility-validator.api")
        rootApiFile.shouldBeAFile()
        rootApiFile.readText().shouldContain(apiOf("com/kotlin/jvm/sandbox/project/Main"))
        val libraryApiDir: File = projectDir.resolve("library/api")
        libraryApiDir.shouldBeADirectory()
        val libraryApiFile: File = libraryApiDir.resolve("library.api")
        libraryApiFile.shouldBeAFile()
        libraryApiFile
            .readText()
            .shouldContain(apiOf("com/kotlin/jvm/sandbox/project/library/Main"))
    }

    @Test
    fun `GIVEN binaryCompatibilityValidator WHEN fixing the checks THEN the API is dumped`() {
        val projectDir: File = xdlSandbox(SANDBOX)
        build(projectDir, "fixChecks", "--dry-run").apply {
            shouldContainInOrder(":apiDump SKIPPED", ":dumpApi SKIPPED", ":fixChecks SKIPPED")
            shouldContainInOrder(":library:apiDump SKIPPED", ":library:dumpApi SKIPPED")
        }
        build(projectDir, "checkApi", "--dry-run").apply {
            shouldContainInOrder(":apiCheck SKIPPED", ":checkApi SKIPPED")
            shouldContainInOrder(":library:apiCheck SKIPPED", ":library:checkApi SKIPPED")
        }
    }

    @Test
    fun `GIVEN binaryCompatibilityValidator in a subproject WHEN building THEN the build fails`() {
        GradleBuilder.buildAndFail(
                xdlGradleVersion,
                xdlSandbox("config/binary-compatibility-validator/subproject"),
                "tasks",
            )
            .output
            .shouldContain(
                "`binaryCompatibilityValidator` must be applied only on the root project"
            )
    }

    @Test
    fun `GIVEN binaryCompatibilityValidator disabled WHEN building THEN it is not applied`() {
        val output: String =
            build(
                xdlSandbox(
                    "config/binary-compatibility-validator/binary-compatibility-validator-disabled"
                ),
                "tasks",
                "--all",
            )
        output.shouldContain(CONFIG_ENABLED_LOG)
        output.shouldNotContain(BINARY_COMPATIBILITY_VALIDATOR_ENABLED_LOG)
        output.shouldNotContain("apiDump")
        output.shouldNotContain("dumpApi")
    }
}

private const val SANDBOX: String =
    "config/binary-compatibility-validator/binary-compatibility-validator"

private val CONFIG_ENABLED_LOG: String = lifecycle("config") { "Feature 'config' enabled on ':'" }

private val BINARY_COMPATIBILITY_VALIDATOR_ENABLED_LOG: String =
    lifecycle("binaryCompatibilityValidator") {
        "Feature 'binaryCompatibilityValidator' enabled on ':'"
    }

private fun apiOf(className: String): String =
    """
    |public final class $className {
    |	public fun <init> ()V
    |}
    """
        .trimMargin()

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
