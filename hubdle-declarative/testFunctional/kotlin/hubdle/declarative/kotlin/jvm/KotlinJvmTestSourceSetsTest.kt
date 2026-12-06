package hubdle.declarative.kotlin.jvm

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.file.shouldExist
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class KotlinJvmTestSourceSetsTest {

    @Test
    fun `GIVEN testIntegration WHEN building THEN it is configured without testFunctional`() {
        val projectDir: File = xdlSandbox("kotlin/jvm/test-integration")
        build(projectDir, "tasks", "--all").apply {
            shouldContain("compileTestIntegrationKotlin")
            shouldNotContain("compileTestFunctionalKotlin")
            shouldContain("integrationTest")
            shouldNotContain("functionalTest")
        }
        build(projectDir, "check", "--dry-run").shouldContain(":integrationTest SKIPPED")
        build(projectDir, "build")
        projectDir
            .resolve("build/test-results/integrationTest")
            .resolve("TEST-com.kotlin.jvm.KotlinJvmIntegrationTest.xml")
            .shouldExist()
    }

    @Test
    fun `GIVEN testFunctional WHEN building THEN it is configured without testIntegration`() {
        val projectDir: File = xdlSandbox("kotlin/jvm/test-functional")
        build(projectDir, "tasks", "--all").apply {
            shouldContain("compileTestFunctionalKotlin")
            shouldNotContain("compileTestIntegrationKotlin")
            shouldContain("functionalTest")
            shouldNotContain("integrationTest")
        }
        build(projectDir, "check", "--dry-run").shouldContain(":functionalTest SKIPPED")
        build(projectDir, "build")
        projectDir
            .resolve("build/test-results/functionalTest")
            .resolve("TEST-com.kotlin.jvm.KotlinJvmFunctionalTest.xml")
            .shouldExist()
    }
}

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(xdlGradleVersion, projectDir, *arguments).output
