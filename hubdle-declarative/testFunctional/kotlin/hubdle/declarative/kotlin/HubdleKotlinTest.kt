package hubdle.declarative.kotlin

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldContainInOrder
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

internal class HubdleKotlinTest {

    @Test
    fun `GIVEN kotlin WHEN building THEN kotlin is applied without a Kotlin plugin`() {
        val output: String = build("kotlin/kotlin")
        output.shouldContainInOrder(HUBDLE_ENABLED_LOG, KOTLIN_ENABLED_LOG)
        output.shouldNotContain(JVM_ENABLED_LOG)
        output.shouldNotContain(COMPILE_KOTLIN)
    }

    @Test
    fun `GIVEN kotlin disabled WHEN building THEN kotlin and jvm are not applied`() {
        val output: String = build("kotlin/kotlin-disabled")
        output.shouldContain(HUBDLE_ENABLED_LOG)
        output.shouldNotContain(KOTLIN_ENABLED_LOG)
        output.shouldNotContain(JVM_ENABLED_LOG)
        output.shouldNotContain(COMPILE_KOTLIN)
    }

    @Test
    fun `GIVEN hubdle disabled WHEN building THEN kotlin and jvm are not applied`() {
        val output: String = build("kotlin/hubdle-disabled")
        output.shouldNotContain(HUBDLE_ENABLED_LOG)
        output.shouldNotContain(KOTLIN_ENABLED_LOG)
        output.shouldNotContain(JVM_ENABLED_LOG)
        output.shouldNotContain(COMPILE_KOTLIN)
    }
}

private const val COMPILE_KOTLIN: String = "compileKotlin"

private val HUBDLE_ENABLED_LOG: String = lifecycle("hubdle") { "Feature 'hubdle' enabled on ':'" }

private val KOTLIN_ENABLED_LOG: String = lifecycle("kotlin") { "Feature 'kotlin' enabled on ':'" }

private val JVM_ENABLED_LOG: String = lifecycle("jvm") { "Feature 'jvm' enabled on ':'" }

private fun build(sandboxPath: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            xdlSandbox(sandboxPath),
            "tasks",
            "--all",
            "-Phubdle.logging.enabled=true",
        )
        .output
