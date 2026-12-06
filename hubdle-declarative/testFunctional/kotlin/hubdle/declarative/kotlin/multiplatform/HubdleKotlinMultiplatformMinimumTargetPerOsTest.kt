package hubdle.declarative.kotlin.multiplatform

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinMultiplatformMinimumTargetPerOsTest {

    @Test
    fun `GIVEN minimumTargetPerOs and native groups WHEN listing the tasks THEN only the host targets are added`() {
        val output: String = build(xdlSandbox("$BASE_PATH/groups"), "tasks", "--all")
        compiledTargets(output)
            .shouldContainExactlyInAnyOrder(
                when {
                    isMacOs -> APPLE_TARGETS
                    isLinux -> listOf("LinuxX64")
                    isWindows -> listOf("MingwX64")
                    else -> emptyList()
                }
            )
    }

    @Test
    fun `GIVEN minimumTargetPerOs and native allEnabled WHEN listing the tasks THEN only the host targets are added`() {
        val output: String = build(xdlSandbox("$BASE_PATH/native"), "tasks", "--all")
        compiledTargets(output)
            .shouldContainExactlyInAnyOrder(
                when {
                    isMacOs -> APPLE_TARGETS
                    isLinux -> listOf("LinuxArm64", "LinuxX64")
                    isWindows -> listOf("MingwX64")
                    else -> emptyList()
                }
            )
    }
}

private const val BASE_PATH: String = "kotlin/multiplatform/minimum-target-per-os"

private val APPLE_TARGETS: List<String> =
    listOf(
        "IosArm64",
        "IosSimulatorArm64",
        "IosX64",
        "MacosArm64",
        "TvosArm64",
        "TvosSimulatorArm64",
        "WatchosArm64",
        "WatchosDeviceArm64",
        "WatchosSimulatorArm64",
    )

private val NATIVE_COMPILE_TASK: Regex =
    Regex("""^compileKotlin((?:Ios|Macos|Tvos|Watchos|Linux|Mingw)\w+) """, RegexOption.MULTILINE)

private val osName: String = System.getProperty("os.name").lowercase()

private val isLinux: Boolean = osName.startsWith("linux")

private val isMacOs: Boolean = osName.startsWith("mac")

private val isWindows: Boolean = osName.startsWith("windows")

private fun compiledTargets(output: String): List<String> =
    NATIVE_COMPILE_TASK.findAll(output).map { match: MatchResult -> match.groupValues[1] }.toList()

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
