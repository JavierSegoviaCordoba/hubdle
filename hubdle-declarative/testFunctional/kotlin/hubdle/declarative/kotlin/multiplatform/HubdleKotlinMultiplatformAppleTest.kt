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

internal class HubdleKotlinMultiplatformAppleTest {

    @Test
    fun `GIVEN apple targets WHEN listing the tasks THEN only the enabled targets are added`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/apple")
        build(projectDir, "tasks", "--all").apply {
            for (group: String in listOf("apple", "ios", "macos", "tvos", "watchos")) {
                shouldContain(enabledLog(group))
            }
            shouldContain(compileTask("IosArm64"))
            shouldContain(compileTask("IosSimulatorArm64"))
            shouldContain(compileTask("MacosArm64"))
            shouldContain(compileTask("TvosArm64"))
            shouldContain(compileTask("TvosSimulatorArm64"))
            shouldContain(compileTask("WatchosArm64"))
            shouldNotContain(compileTask("IosX64"))
            shouldNotContain(compileTask("WatchosDeviceArm64"))
            shouldNotContain(compileTask("WatchosSimulatorArm64"))
        }
    }

    @Test
    fun `GIVEN apple dependencies WHEN building THEN they are added to the apple source sets`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/apple")
        dependencies(projectDir, "appleMainImplementation")
            .shouldContain(dependency("apple-implementation"))
        dependencies(projectDir, "appleTestImplementation").shouldContain(dependency("apple-test"))
        dependencies(projectDir, "iosMainImplementation")
            .shouldContain(dependency("ios-implementation"))
        dependencies(projectDir, "iosArm64MainImplementation")
            .shouldContain(dependency("ios-arm64-implementation"))
        dependencies(projectDir, "iosArm64TestImplementation")
            .shouldContain(dependency("ios-arm64-test"))
    }

    @Test
    fun `publish normal 2`() {
        val output: String = build(xdlSandbox("$BASE_PATH/apple-all-enabled"), "tasks", "--all")
        val publications: List<String> =
            PUBLISH_TASK.findAll(output).map { match: MatchResult -> match.groupValues[1] }.toList()
        publications.shouldContainExactlyInAnyOrder(
            "KotlinMultiplatform",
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
    }

    @Test
    fun `GIVEN apple disabled WHEN listing the tasks THEN there are no apple targets`() {
        build(xdlSandbox("$BASE_PATH/apple-disabled"), "tasks", "--all").apply {
            shouldContain(lifecycle("multiplatform") { "Feature 'multiplatform' enabled on ':'" })
            shouldNotContain(enabledLog("apple"))
            shouldNotContain(enabledLog("ios"))
            shouldNotContain("compileKotlinIos")
            shouldNotContain("compileKotlinMacos")
        }
    }
}

private const val BASE_PATH: String = "kotlin/multiplatform/apple"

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
