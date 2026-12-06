package hubdle.declarative.kotlin.jvm

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinJvmFeaturesApplicationTest {

    @Test
    fun `GIVEN application WHEN running THEN the main class is executed`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/application")
        val output: String = build(projectDir, "run", "installDist")
        output.shouldContain(APPLICATION_ENABLED_LOG)
        output.shouldContain(GREETING)
        projectDir.resolve("build/install/application/bin/application").isFile.shouldBeTrue()
    }

    @Test
    fun `GIVEN application disabled WHEN listing the tasks THEN there is no run task`() {
        val output: String = build(xdlSandbox("$BASE_PATH/application-disabled"), "tasks")
        output.shouldNotContain(APPLICATION_ENABLED_LOG)
        output.shouldNotContain(RUN_TASK)
    }
}

private const val BASE_PATH: String = "kotlin/jvm/features"

private const val GREETING: String = "Hello from Hubdle Declarative"

private const val RUN_TASK: String = "run - Runs this project as a JVM application"

private val APPLICATION_ENABLED_LOG: String =
    lifecycle("application") { "Feature 'application' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
