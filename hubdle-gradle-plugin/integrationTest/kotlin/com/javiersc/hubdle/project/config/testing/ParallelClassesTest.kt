package com.javiersc.hubdle.project.config.testing

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.config.testing.HubdleConfigTestingExtension
import hubdle
import io.kotest.matchers.shouldBe
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test as TestTask
import org.gradle.kotlin.dsl.named

internal class ParallelClassesTest : GradleProjectTest() {

    @Test
    fun `test classes run in parallel by default`() {
        parallelClassesTest { isParallel("test").shouldBe(true) }
    }

    @Test
    fun `integration test classes do not run in parallel`() {
        parallelClassesTest { isParallel("integrationTest").shouldBe(false) }
    }

    @Test
    fun `test classes do not run in parallel if it is disabled`() {
        parallelClassesTest(testing = { testing -> testing.parallelClasses(false) }) {
            isParallel("test").shouldBe(false)
        }
    }

    @Test
    fun `test classes do not run in parallel with JUnit 4`() {
        parallelClassesTest(
            testing = { testing ->
                testing.options.set(HubdleConfigTestingExtension.Options.JUnit)
            }
        ) {
            isParallel("test").shouldBe(false)
        }
    }

    private fun parallelClassesTest(
        testing: (HubdleConfigTestingExtension) -> Unit = {},
        test: Project.() -> Unit,
    ) {
        gradleProjectTest(name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.format { format -> format.isEnabled.set(false) }
                    config.testing(testing)
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.jvm { jvm -> jvm.integrationTest() } }
            }

            project.evaluate()

            test()
        }
    }

    private fun Project.isParallel(name: String): Boolean {
        val arguments: List<String> =
            tasks.named<TestTask>(name).get().jvmArgumentProviders.flatMap { provider ->
                provider.asArguments()
            }
        return "-Djunit.jupiter.execution.parallel.enabled=true" in arguments
    }
}
