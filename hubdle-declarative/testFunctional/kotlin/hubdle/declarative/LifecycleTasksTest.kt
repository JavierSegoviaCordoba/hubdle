package hubdle.declarative

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldContainInOrder
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class LifecycleTasksTest {

    @Test
    fun `GIVEN hubdle WHEN listing the tasks THEN the lifecycle tasks are registered`() {
        build(xdlSandbox("lifecycle/tasks"), "tasks", "--all").apply {
            shouldContain("fixChecks")
            shouldContain("generate")
            shouldContain("tests")
            shouldContain("prepareKotlinIdeaImport")
        }
    }

    @Test
    fun `GIVEN hubdle WHEN assembling and checking THEN generate and tests are run`() {
        val projectDir: File = xdlSandbox("lifecycle/tasks")
        build(projectDir, "assemble", "--dry-run")
            .shouldContainInOrder(":generate SKIPPED", ":assemble SKIPPED")
        build(projectDir, "check", "--dry-run")
            .shouldContainInOrder(":tests SKIPPED", ":check SKIPPED")
    }

    @Test
    fun `GIVEN hubdle and Kotlin JVM WHEN running the tests THEN the test tasks are run`() {
        build(xdlSandbox("lifecycle/kotlin-jvm"), "tests", "--dry-run")
            .shouldContainInOrder(":test SKIPPED", ":tests SKIPPED")
    }

    @Test
    fun `GIVEN hubdle and Kotlin JVM WHEN preparing the IDEA import THEN the task is run`() {
        build(xdlSandbox("lifecycle/kotlin-jvm"), "prepareKotlinIdeaImport", "--dry-run")
            .shouldContain(":prepareKotlinIdeaImport SKIPPED")
    }

    @Test
    fun `GIVEN hubdle disabled WHEN listing the tasks THEN the lifecycle tasks are not registered`() {
        build(xdlSandbox("hubdle-disabled"), "tasks", "--all").apply {
            shouldNotContain("fixChecks")
            shouldNotContain("generate")
            shouldNotContain("tests -")
            shouldNotContain("prepareKotlinIdeaImport")
        }
    }
}

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(xdlGradleVersion, projectDir, *arguments).output
