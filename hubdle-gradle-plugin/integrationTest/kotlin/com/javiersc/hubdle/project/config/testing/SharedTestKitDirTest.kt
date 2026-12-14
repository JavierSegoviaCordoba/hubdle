package com.javiersc.hubdle.project.config.testing

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.config.testing.HubdleConfigTestingExtension
import hubdle
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.string.shouldNotStartWith
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.api.tasks.testing.Test as TestTask
import org.gradle.kotlin.dsl.withType

internal class SharedTestKitDirTest : GradleProjectTest() {

    @Test
    fun `test tasks share the TestKit directory`() {
        sharedTestKitDirTest {
            val testKitDir: String = gradle.gradleUserHomeDir.resolve("testkit").absolutePath
            val testKitDirArgument = "$TEST_KIT_DIR_PROPERTY$testKitDir"
            val arguments: List<List<String>> = testTasksArguments()
            arguments.shouldNotBeEmpty()
            for (taskArguments: List<String> in arguments) {
                taskArguments.shouldContain(testKitDirArgument)
            }
        }
    }

    @Test
    fun `test tasks use their own TestKit directory if sharing is disabled`() {
        sharedTestKitDirTest(testing = { testing -> testing.sharedTestKitDir(false) }) {
            for (taskArguments: List<String> in testTasksArguments()) {
                for (argument: String in taskArguments) {
                    argument.shouldNotStartWith(TEST_KIT_DIR_PROPERTY)
                }
            }
        }
    }

    private fun sharedTestKitDirTest(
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
                hubdle.kotlin { kotlin -> kotlin.jvm() }
            }

            project.evaluate()

            test()
        }
    }

    private fun Project.testTasksArguments(): List<List<String>> =
        tasks.withType<TestTask>().map { task: TestTask ->
            task.jvmArgumentProviders.flatMap { provider -> provider.asArguments() }
        }

    private companion object {
        const val TEST_KIT_DIR_PROPERTY: String = "-Dorg.gradle.testkit.dir="
    }
}
