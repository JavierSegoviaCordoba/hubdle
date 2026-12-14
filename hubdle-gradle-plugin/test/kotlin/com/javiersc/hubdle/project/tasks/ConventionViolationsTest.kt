package com.javiersc.hubdle.project.tasks

import com.javiersc.hubdle.project.tasks._internal.lifecycle.conventionViolations
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test
import org.junit.jupiter.api.io.TempDir

internal class ConventionViolationsTest {

    @TempDir private lateinit var projectDir: File

    @Test
    fun `unused source directories`() {
        createFiles(
            "main/kotlin/a.kt",
            "testFunctional/kotlin/aTest.kt",
            "testIntegration/java/ATest.java",
        )

        val message: String = violations(sourceDirs = listOf("main/kotlin")).shouldNotBeNull()

        message.shouldContain(
            "These directories are not in any source set, so their sources are not compiled:"
        )
        message.shouldContain(
            "- testFunctional/kotlin (the `testFunctional` source set is `functionalTest` now)"
        )
        message.shouldContain(
            "- testIntegration/java (the `testIntegration` source set is `integrationTest` now)"
        )
        message.shouldNotContain("main/kotlin")
    }

    @Test
    fun `source directories of other projects, the build directory and hidden directories`() {
        createFiles(
            "main/kotlin/a.kt",
            "library/build.gradle.kts",
            "library/main/kotlin/b.kt",
            "build/generated/kotlin/c.kt",
            ".gradle/kotlin/d.kt",
        )

        violations(sourceDirs = listOf("main/kotlin")).shouldBeNull()
    }

    @Test
    fun `kotlin multiplatform source directories`() {
        createFiles(
            "common/main/kotlin/a.kt",
            "common/test/kotlin/aTest.kt",
            "jvm/main/kotlin/b.kt",
            "jvm/test/kotlin/bTest.kt",
        )
        val sourceDirs: List<String> =
            listOf("common/main/kotlin", "common/test/kotlin", "jvm/main/kotlin", "jvm/test/kotlin")

        violations(sourceDirs = sourceDirs).shouldBeNull()
        violations(sourceDirs = sourceDirs.drop(1))
            .shouldNotBeNull()
            .shouldContain("- common/main/kotlin")
    }

    @Test
    fun `unchecked abi dumps`() {
        createFiles("main/kotlin/a.kt", "api/sandbox-project.api")

        val message: String = violations(sourceDirs = listOf("main/kotlin")).shouldNotBeNull()

        message.shouldContain(
            "These ABI dumps are not checked, the binary compatibility validator is not enabled:"
        )
        message.shouldContain("- api/sandbox-project.api")
    }

    @Test
    fun `checked abi dumps`() {
        createFiles("main/kotlin/a.kt", "api/sandbox-project.api")

        violations(sourceDirs = listOf("main/kotlin"), binaryCompatibilityValidatorEnabled = true)
            .shouldBeNull()
    }

    private fun createFiles(vararg paths: String) {
        for (path: String in paths) {
            projectDir.resolve(path).apply { parentFile.mkdirs() }.writeText("")
        }
    }

    private fun violations(
        sourceDirs: List<String>,
        binaryCompatibilityValidatorEnabled: Boolean = false,
    ): String? =
        conventionViolations(
            projectDir = projectDir,
            sourceDirs = sourceDirs.map(projectDir::resolve),
            binaryCompatibilityValidatorEnabled = binaryCompatibilityValidatorEnabled,
        )
}
