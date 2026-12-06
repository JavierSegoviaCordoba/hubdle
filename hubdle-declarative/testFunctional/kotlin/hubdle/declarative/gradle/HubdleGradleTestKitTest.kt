package hubdle.declarative.gradle

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.file.shouldExist
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleGradleTestKitTest {

    @Test
    fun `functional tests run against the plugin and its project dependencies published to the functional test repository`() {
        val projectDir: File = xdlSandbox("gradle/testkit/testkit")
        val output: String =
            GradleBuilder.build(
                    xdlGradleVersion,
                    projectDir,
                    ":example-gradle-plugin:functionalTest",
                    "-Phubdle.logging.enabled=true",
                )
                .output

        output.shouldContain(
            lifecycle("testKit") { "Feature 'testKit' enabled on ':example-library'" }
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
    fun `GIVEN a TestKit library with testFunctional WHEN testing THEN the functional tests run`() {
        val projectDir: File = xdlSandbox("gradle/testkit/testkit-library-test-functional")
        val output: String =
            GradleBuilder.build(xdlGradleVersion, projectDir, "functionalTest").output
        output.shouldContain("Task :compileTestFunctionalKotlin")
        output.shouldContain("Task :functionalTest")
        projectDir
            .resolve("build/test-results/functionalTest")
            .resolve("TEST-com.example.testkit.GreetingFunctionalTest.xml")
            .shouldExist()
    }
}
