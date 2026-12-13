package com.javiersc.hubdle.project.config.documentation.changelog

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import kotlin.test.Test
import org.gradle.testkit.runner.TaskOutcome

internal class AddChangelogItemTest : GradleTestKitTest() {

    private val basePath = "config/documentation/changelog/add-changelog-item"

    @Test
    fun `added configuration cache 1`() {
        gradleTestKitTest("$basePath/sandbox-added-configuration-cache-1") {
            withArgumentsFromTXT()
            build()
            projectDir.testChangelog()
            testConfigurationCache(expectTaskOutcome = TaskOutcome.UP_TO_DATE)
        }
    }
}
