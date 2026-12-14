package com.javiersc.hubdle.project.tasks

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.string.shouldContain
import kotlin.test.Test

internal class CheckConventionsTest : GradleTestKitTest() {

    private val basePath = "tasks/check-conventions"

    @Test
    fun `check conventions 1`() {
        gradleTestKitTest("$basePath/1", name = "sandbox-project") {
            withArguments("checkConventions", "--configuration-cache", "--no-scan")
            build()
            build().output.shouldContain("Reusing configuration cache")

            for (task in listOf("check", "tests")) {
                withArguments(task, "--dry-run", "--no-scan")
                val output: String = build().output
                output.shouldContain(":checkConventions SKIPPED")
                output.shouldContain(":library:checkConventions SKIPPED")
            }
        }
    }
}
