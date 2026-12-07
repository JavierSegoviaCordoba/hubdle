package hubdle.declarative.kotlin.gradle

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinGradleLibraryTest {

    @Test
    fun `functional tests run against the plugin and its project dependencies published to the functional test repository`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/testkit")
        val output: String = build(projectDir, ":example-gradle-plugin:functionalTest")

        output.shouldContain(lifecycle(NAME) { "Feature '$NAME' enabled on ':example-library'" })
        output.shouldContain(
            lifecycle(NAME) {
                "Project ':example-library' is published to the functional tests repository"
            }
        )
        output.shouldContain("Task :example-library:installForFunctionalTest")
        output.shouldContain("Task :example-gradle-plugin:installForFunctionalTest")
        output.shouldContain("Task :example-gradle-plugin:functionalTest")
        output.shouldNotContain("Task :example-gradle-plugin:compileTestFunctionalKotlin")
        projectDir
            .resolve("build/functionalTestRepo/com/example/testkit")
            .listFiles()
            .orEmpty()
            .map(File::getName)
            .shouldNotBeEmpty()
        projectDir
            .resolve("example-gradle-plugin/build/test-results")
            .walkTopDown()
            .filter { file: File ->
                file.name == "TEST-com.example.testkit.ExampleFunctionalTest.xml"
            }
            .toList()
            .shouldNotBeEmpty()
    }

    @Test
    fun `GIVEN gradleLibrary with jvmToolchain WHEN building THEN the toolchain is used`() {
        val output: String =
            GradleBuilder.buildAndFail(
                    xdlGradleVersion,
                    xdlSandbox("$BASE_PATH/gradle-library-jvm-toolchain"),
                    "build",
                    LOGGING_ENABLED,
                )
                .output
        output.shouldContain(lifecycle("features") { "Feature 'features' enabled on ':'" })
        output.shouldContain(lifecycle("jvmToolchain") { "Project ':' uses the JVM toolchain '8'" })
        output.shouldContain("languageVersion=8")
        output.shouldContain("vendor matching('hubdle-missing-vendor')")
    }

    @Test
    fun `GIVEN gradleLibrary disabled WHEN building THEN the Gradle library is not configured`() {
        build(xdlSandbox("$BASE_PATH/gradle-library-disabled"), "tasks", "--all").apply {
            shouldNotContain(lifecycle(NAME) { "Feature '$NAME' enabled on ':'" })
            shouldNotContain("compileKotlin")
            shouldNotContain("installForFunctionalTest")
        }
    }
}

private const val BASE_PATH: String = "kotlin/gradle/library"

private const val NAME: String = "gradleLibrary"

private const val LOGGING_ENABLED: String = "-Phubdle.logging.enabled=true"

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(xdlGradleVersion, projectDir, *arguments, LOGGING_ENABLED).output
