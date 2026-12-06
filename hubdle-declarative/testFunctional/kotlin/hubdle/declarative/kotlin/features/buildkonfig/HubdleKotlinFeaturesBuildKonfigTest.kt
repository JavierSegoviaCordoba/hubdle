package hubdle.declarative.kotlin.features.buildkonfig

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinFeaturesBuildKonfigTest {

    @Test
    fun `GIVEN buildKonfig WHEN building THEN the konfig object is generated`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/build-konfig")
        val output: String = build(projectDir, "build")
        output.shouldContain(BUILD_KONFIG_ENABLED_LOG)
        output.shouldContain(":$GENERATE_BUILD_KONFIG")
        projectDir.resolve(TEST_RESULT).isFile.shouldBeTrue()
    }

    @Test
    fun `GIVEN buildKonfig disabled WHEN building THEN the plugin is not applied`() {
        val output: String = build(xdlSandbox("$BASE_PATH/build-konfig-disabled"), "tasks", "--all")
        output.shouldNotContain(BUILD_KONFIG_ENABLED_LOG)
        output.shouldNotContain(GENERATE_BUILD_KONFIG)
    }

    @Test
    fun `GIVEN buildKonfig and android library WHEN building THEN the plugin is not applied`() {
        val output: String =
            build(xdlSandbox("$BASE_PATH/build-konfig-android-library"), "tasks", "--all")
        output.shouldContain(BUILD_KONFIG_ENABLED_LOG)
        output.shouldNotContain(GENERATE_BUILD_KONFIG)
    }
}

private const val BASE_PATH: String = "kotlin/features/build-konfig"

private const val GENERATE_BUILD_KONFIG: String = "generateBuildKonfig"

private const val TEST_RESULT: String =
    "build/test-results/test/TEST-com.kotlin.jvm.KotlinJvmTest.xml"

private val BUILD_KONFIG_ENABLED_LOG: String =
    lifecycle("buildKonfig") { "Feature 'buildKonfig' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
