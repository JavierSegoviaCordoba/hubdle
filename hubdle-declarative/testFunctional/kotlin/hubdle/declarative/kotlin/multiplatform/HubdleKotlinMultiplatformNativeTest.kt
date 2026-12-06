package hubdle.declarative.kotlin.multiplatform

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinMultiplatformNativeTest {

    @Test
    fun `GIVEN native targets WHEN listing the tasks THEN only the enabled targets are added`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/native")
        build(projectDir, "tasks", "--all").apply {
            for (group: String in listOf("linux", "mingw", "native")) {
                shouldContain(enabledLog(group))
            }
            shouldContain(compileTask("LinuxArm64"))
            shouldContain(compileTask("LinuxX64"))
            shouldContain(compileTask("MingwX64"))
            shouldNotContain("compileKotlinAndroidNative")
            shouldNotContain("compileKotlinIos")
        }
    }

    @Test
    fun `GIVEN native dependencies WHEN building THEN they are added to the native source sets`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/native")
        dependencies(projectDir, "nativeMainImplementation")
            .shouldContain(dependency("native-implementation"))
        dependencies(projectDir, "nativeTestImplementation")
            .shouldContain(dependency("native-test"))
        dependencies(projectDir, "linuxMainImplementation")
            .shouldContain(dependency("linux-implementation"))
        dependencies(projectDir, "linuxX64MainImplementation")
            .shouldContain(dependency("linux-x64-implementation"))
    }

    @Test
    fun `publish normal 2`() {
        val output: String = build(xdlSandbox("$BASE_PATH/native-all-enabled"), "tasks", "--all")
        val publications: List<String> =
            PUBLISH_TASK.findAll(output).map { match: MatchResult -> match.groupValues[1] }.toList()
        publications.shouldContainExactlyInAnyOrder(
            "KotlinMultiplatform",
            "IosArm64",
            "IosSimulatorArm64",
            "IosX64",
            "LinuxArm64",
            "LinuxX64",
            "MacosArm64",
            "MingwX64",
            "TvosArm64",
            "TvosSimulatorArm64",
            "WatchosArm64",
            "WatchosDeviceArm64",
            "WatchosSimulatorArm64",
        )
    }

    @Test
    fun `GIVEN native and linux disabled WHEN listing the tasks THEN there are no native targets`() {
        build(xdlSandbox("$BASE_PATH/native-disabled"), "tasks", "--all").apply {
            shouldContain(lifecycle("multiplatform") { "Feature 'multiplatform' enabled on ':'" })
            shouldNotContain(enabledLog("native"))
            shouldNotContain(enabledLog("linux"))
            shouldNotContain("compileKotlinLinux")
            shouldNotContain("compileKotlinMingw")
        }
    }
}

private const val BASE_PATH: String = "kotlin/multiplatform/native"

private val PUBLISH_TASK: Regex =
    Regex("""^publish(\w+)PublicationToMavenLocal """, RegexOption.MULTILINE)

private fun enabledLog(name: String): String = lifecycle(name) { "Feature '$name' enabled on ':'" }

private fun compileTask(target: String): String = "compileKotlin$target "

private fun dependency(name: String): String = "org.example:$name:1.0.0 (n)"

private fun dependencies(projectDir: File, configuration: String): String =
    build(projectDir, "dependencies", "--configuration", configuration)

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
