package com.javiersc.hubdle.project.tasks

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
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

    @Test
    fun `check conventions unused source directories 1`() {
        gradleTestKitTest("$basePath/unused-source-directories-1", name = "sandbox-project") {
            withArgumentsFromTXT()
            val output: String = buildAndFail().output
            output.shouldContain(
                "These directories are not in any source set, so their sources are not compiled:"
            )
            output.shouldContain(
                "- testFunctional/kotlin (the `testFunctional` source set is `functionalTest` now)"
            )
            output.shouldContain(
                "- testIntegration/java (the `testIntegration` source set is `integrationTest` now)"
            )
            output.shouldNotContain("main/kotlin")
        }
    }

    @Test
    fun `check conventions unchecked abi dumps 1`() {
        gradleTestKitTest("$basePath/unchecked-abi-dumps-1", name = "sandbox-project") {
            withArgumentsFromTXT()
            val output: String = buildAndFail().output
            output.shouldContain(
                "These ABI dumps are not checked, the binary compatibility validator is not enabled:"
            )
            output.shouldContain("- api/sandbox-project.api")
        }
    }

    @Test
    fun `check conventions checked abi dumps 1`() {
        gradleTestKitTest("$basePath/checked-abi-dumps-1", name = "sandbox-project") {
            withArgumentsFromTXT()
            build().output.shouldNotContain("These ABI dumps are not checked")
        }
    }

    @Test
    fun `check conventions disabled by default 1`() {
        gradleTestKitTest("$basePath/disabled-by-default-1", name = "sandbox-project") {
            withArgumentsFromTXT()
            build().output.shouldNotContain("checkConventions")
        }
    }

    @Test
    fun `check conventions kotlin multiplatform 1`() {
        gradleTestKitTest("$basePath/kotlin-multiplatform-1", name = "sandbox-project") {
            gradlewArgumentFromTXT()
        }
    }
}
