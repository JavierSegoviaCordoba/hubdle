package com.javiersc.hubdle.project.gradle

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.string.shouldContain
import java.io.File
import org.junit.jupiter.api.Test

internal class GradleTestKitPluginTest : GradleTestKitTest() {

    @Test
    fun `functional tests run against the plugin and its project dependencies published to the functional test repository`() {
        gradleTestKitTest(SANDBOX_PATH) {
            val output: String =
                gradlew(":example-gradle-plugin:functionalTest", "--no-scan").output

            output.shouldContain("Task :example-library:installForFunctionalTest")
            output.shouldContain("Task :example-gradle-plugin:installForFunctionalTest")
            output.shouldContain("Task :example-gradle-plugin:functionalTest")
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
    }
}

private const val SANDBOX_PATH: String = "gradle/testkit"
