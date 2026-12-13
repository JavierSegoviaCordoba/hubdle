package com.javiersc.hubdle.project.config

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.TaskOutcome

internal class PublishingTest : GradleTestKitTest() {

    private val basePath: String = "config/publishing"

    private val mavenLocalTestPath: File =
        File(System.getProperty("user.home"))
            .resolve("mavenLocalTest/repository/com/config/publishing/")

    @BeforeTest
    fun `clean mavenLocalTest_com_config_publishing before test`() {
        mavenLocalTestPath.deleteRecursively()
    }

    @AfterTest
    fun `clean mavenLocalTest_com_config_publishing after test`() {
        mavenLocalTestPath.deleteRecursively()
    }

    @Test
    fun `check is semver 1`() {
        gradleTestKitTest("$basePath/check-is-semver-1") {
            withArguments("checkIsSemver", "--no-scan")
                .buildAndFail()
                .output
                .shouldContain("Only semantic versions can be published (current: 1.0.0.1+abc)")

            val result: BuildResult =
                withArguments("checkIsSemver", "publishToMavenLocalTest", "--no-scan").build()
            result.task(":checkIsSemver")?.outcome.shouldBe(TaskOutcome.SUCCESS)
        }
    }
}
