package hubdle.declarative.config.testing

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleConfigTestingTest {

    @Test
    fun `GIVEN config WHEN testing THEN the test tasks share the TestKit directory`() {
        val output: String = build(xdlSandbox("$BASE_PATH/shared-testkit-dir"), "test")
        output.shouldContain(TESTING_ENABLED_LOG)
        output.shouldContain("options=JUnitPlatform")
        output.shouldContain("showStandardStreams=true, sharedTestKitDir=true")
        output.shouldContain("TestKit dir: testkit")
    }

    @Test
    fun `GIVEN custom testing WHEN testing THEN the test tasks use it`() {
        val output: String = build(xdlSandbox("$BASE_PATH/testing-custom"), "test")
        output.shouldContain(TESTING_ENABLED_LOG)
        output.shouldContain(
            lifecycle("testing") {
                "Task ':test' configured with Testing(options=JUnit, maxParallelForks=3, " +
                    "showStandardStreams=false, sharedTestKitDir=false)"
            }
        )
        output.shouldNotContain("Custom testing standard stream")
    }

    @Test
    fun `GIVEN testing disabled WHEN building THEN the test tasks are not configured`() {
        val output: String = build(xdlSandbox("$BASE_PATH/testing-disabled"), "tasks", "--all")
        output.shouldNotContain(TESTING_ENABLED_LOG)
        output.shouldNotContain("configured with Testing")
    }

    @Test
    fun `GIVEN testing disabled by property WHEN building THEN the defaults are not applied`() {
        val output: String =
            build(
                xdlSandbox("$BASE_PATH/shared-testkit-dir"),
                "tasks",
                "--all",
                "-Phubdle.config.testing.enabled=false",
            )
        output.shouldNotContain(TESTING_ENABLED_LOG)
        output.shouldNotContain("configured with Testing")
    }

    @Test
    fun `GIVEN android library WHEN testing THEN the test tasks use JUnit by default`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/testing-android-library")
        val output: String = build(projectDir, "testDebugUnitTest")
        output.shouldContain(TESTING_ENABLED_LOG)
        output.shouldContain("Task ':testDebugUnitTest' configured with Testing(options=JUnit,")
        projectDir
            .resolve(
                "build/test-results/testDebugUnitTest/" +
                    "TEST-com.kotlin.jvm.testing.TestingAndroidLibraryTest.xml"
            )
            .shouldBeAFile()
    }
}

private const val BASE_PATH: String = "config/testing"

private val TESTING_ENABLED_LOG: String =
    lifecycle("testing") { "Feature 'testing' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
