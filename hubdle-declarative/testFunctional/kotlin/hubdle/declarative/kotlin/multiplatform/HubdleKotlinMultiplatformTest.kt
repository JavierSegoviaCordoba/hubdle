package hubdle.declarative.kotlin.multiplatform

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinMultiplatformTest {

    @Test
    fun `GIVEN multiplatform WHEN building THEN the plugin is applied AND common has kotlin-test`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/multiplatform")
        build(projectDir, "build").apply {
            shouldContain(MULTIPLATFORM_ENABLED_LOG)
            shouldContain(COMMON_ENABLED_LOG)
            shouldContain(":allMetadataJar")
        }
        dependencies(projectDir, "commonTestImplementation").apply {
            shouldContain("org.jetbrains.kotlin:kotlin-test (n)")
            shouldContain("org.jetbrains.kotlin:kotlin-test-annotations-common (n)")
        }
    }

    @Test
    fun `GIVEN common dependencies WHEN building THEN they are added to the common source sets`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/multiplatform-dependencies")
        dependencies(projectDir, "commonMainApi").shouldContain(dependency("common-api"))
        dependencies(projectDir, "commonMainImplementation")
            .shouldContain(dependency("common-implementation"))
        dependencies(projectDir, "commonMainCompileOnly")
            .shouldContain(dependency("common-compile-only"))
        dependencies(projectDir, "commonMainRuntimeOnly")
            .shouldContain(dependency("common-runtime-only"))
        dependencies(projectDir, "commonTestImplementation").apply {
            shouldContain(dependency("common-test"))
            shouldContain("org.jetbrains.kotlin:kotlin-test (n)")
        }
    }

    @Test
    fun `GIVEN common disabled WHEN building THEN its dependencies are not added`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/common-disabled")
        dependencies(projectDir, "commonMainImplementation").apply {
            shouldContain(MULTIPLATFORM_ENABLED_LOG)
            shouldNotContain(COMMON_ENABLED_LOG)
            shouldNotContain(dependency("common-implementation"))
        }
    }

    @Test
    fun `GIVEN multiplatform disabled WHEN building THEN the plugin is not applied`() {
        build(xdlSandbox("$BASE_PATH/multiplatform-disabled"), "tasks", "--all").apply {
            shouldNotContain(MULTIPLATFORM_ENABLED_LOG)
            shouldNotContain(COMMON_ENABLED_LOG)
            shouldNotContain("allMetadataJar")
        }
    }
}

private const val BASE_PATH: String = "kotlin/multiplatform"

private val MULTIPLATFORM_ENABLED_LOG: String =
    lifecycle("multiplatform") { "Feature 'multiplatform' enabled on ':'" }

private val COMMON_ENABLED_LOG: String = lifecycle("common") { "Feature 'common' enabled on ':'" }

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
