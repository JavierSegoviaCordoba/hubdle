package hubdle.declarative.kotlin.features.compose

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinFeaturesComposeTest {

    @Test
    fun `GIVEN compose WHEN building THEN the Composable functions are compiled by Compose`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/compose")
        build(projectDir, "build").shouldContain(COMPOSE_ENABLED_LOG)
        build(projectDir, *COMPILER_PLUGIN_CLASSPATH).shouldContain(COMPOSE_COMPILER_PLUGIN)
        projectDir
            .resolve("build/classes/kotlin/main/com/kotlin/jvm/FooKt.class")
            .readBytes()
            .toString(Charsets.ISO_8859_1)
            .shouldContain(COMPOSER)
    }

    @Test
    fun `GIVEN compose disabled WHEN building THEN the Compose plugins are not applied`() {
        val output: String =
            build(xdlSandbox("$BASE_PATH/compose-disabled"), *COMPILER_PLUGIN_CLASSPATH)
        output.shouldNotContain(COMPOSE_ENABLED_LOG)
        output.shouldNotContain(COMPOSE_COMPILER_PLUGIN)
    }
}

private const val BASE_PATH: String = "kotlin/features/compose"

private const val COMPOSE_COMPILER_PLUGIN: String =
    "org.jetbrains.kotlin:kotlin-compose-compiler-plugin"

private const val COMPOSER: String = "androidx/compose/runtime/Composer"

private val COMPILER_PLUGIN_CLASSPATH: Array<String> =
    arrayOf("dependencies", "--configuration", "kotlinCompilerPluginClasspathMain")

private val COMPOSE_ENABLED_LOG: String =
    lifecycle("compose") { "Feature 'compose' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
