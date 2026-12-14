package com.javiersc.hubdle.project.config

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.kotlin.HubdleKotlinExtension
import hubdle
import io.kotest.matchers.collections.shouldContain
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.language.base.plugins.LifecycleBasePlugin.CHECK_TASK_NAME

internal class BinaryCompatibilityValidatorTest : GradleProjectTest() {

    @Test
    fun `binary compatibility validator jvm 1`() {
        binaryCompatibilityValidatorTest { kotlin -> kotlin.jvm() }
    }

    @Test
    fun `binary compatibility validator multiplatform 1`() {
        binaryCompatibilityValidatorTest { kotlin ->
            kotlin.multiplatform { multiplatform ->
                multiplatform.jvm()
                multiplatform.linux { linux -> linux.linuxX64() }
            }
        }
    }

    private fun binaryCompatibilityValidatorTest(kotlin: (HubdleKotlinExtension) -> Unit) {
        gradleProjectTest(name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.binaryCompatibilityValidator()
                    config.format { format -> format.isEnabled.set(false) }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin(kotlin)
            }

            project.evaluate()

            dependencyNames(CHECK_TASK_NAME).shouldContain("checkKotlinAbi")
            dependencyNames("fixChecks").shouldContain("updateKotlinAbi")
        }
    }

    private fun Project.dependencyNames(taskName: String): List<String> {
        val task: Task = tasks.named(taskName).get()
        return task.taskDependencies.getDependencies(task).map(Task::getName)
    }
}
