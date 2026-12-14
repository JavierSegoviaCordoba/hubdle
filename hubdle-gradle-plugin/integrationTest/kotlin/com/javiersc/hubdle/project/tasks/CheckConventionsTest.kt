package com.javiersc.hubdle.project.tasks

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.HubdleExtension
import com.javiersc.hubdle.project.tasks._internal.lifecycle.CheckConventionsTask
import hubdle
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.kotlin.dsl.named
import org.gradle.language.base.plugins.LifecycleBasePlugin.CHECK_TASK_NAME

internal class CheckConventionsTest : GradleProjectTest() {

    @Test
    fun `check conventions disabled by default 1`() {
        checkConventionsTest(isEnabled = false) {
            tasks.names.shouldNotContain(CheckConventionsTask.NAME)
        }
    }

    @Test
    fun `check conventions 1`() {
        checkConventionsTest {
            dependencyNames(CHECK_TASK_NAME).shouldContain(CheckConventionsTask.NAME)
            dependencyNames("tests").shouldContain(CheckConventionsTask.NAME)

            val checkConventions: CheckConventionsTask = checkConventionsTask()
            checkConventions.sourceDirectories.get().shouldContain(sourceDir("main/kotlin"))
            checkConventions.binaryCompatibilityValidatorEnabled.get().shouldBeFalse()
        }
    }

    @Test
    fun `check conventions binary compatibility validator 1`() {
        checkConventionsTest(
            configure = { hubdle ->
                hubdle.config { config -> config.binaryCompatibilityValidator() }
            }
        ) {
            checkConventionsTask().binaryCompatibilityValidatorEnabled.get().shouldBeTrue()
        }
    }

    @Test
    fun `check conventions kotlin multiplatform 1`() {
        val sources: List<String> =
            listOf("common/main/kotlin", "common/test/kotlin", "jvm/main/kotlin", "jvm/test/kotlin")
        checkConventionsTest(
            sources = sources,
            kotlin = { hubdle ->
                hubdle.kotlin { kotlin ->
                    kotlin.multiplatform { multiplatform -> multiplatform.jvm() }
                }
            },
        ) {
            val checkConventions: CheckConventionsTask = checkConventionsTask()
            checkConventions.sourceDirectories
                .get()
                .shouldContainAll(sources.map { source -> sourceDir(source) })
            // It fails if a directory with sources is not in a source set
            checkConventions.checkConventions()
        }
    }

    private fun checkConventionsTest(
        isEnabled: Boolean = true,
        sources: List<String> = listOf("main/kotlin"),
        kotlin: (HubdleExtension) -> Unit = { hubdle -> hubdle.kotlin { kotlin -> kotlin.jvm() } },
        configure: (HubdleExtension) -> Unit = {},
        test: Project.() -> Unit,
    ) {
        gradleProjectTest(name = "sandbox-project") {
            if (isEnabled) {
                val property = "${CheckConventionsTask.PROPERTY}=true"
                projectDir.resolve("gradle.properties").writeText(property)
            }
            for (source: String in sources) {
                projectDir.resolve("$source/Source.kt").apply { parentFile.mkdirs() }.writeText("")
            }

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { extension ->
                extension.config { config ->
                    config.format { format -> format.isEnabled.set(false) }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                kotlin(extension)
                configure(extension)
            }

            project.evaluate()

            test()
        }
    }

    private fun Project.checkConventionsTask(): CheckConventionsTask =
        tasks.named<CheckConventionsTask>(CheckConventionsTask.NAME).get()

    private fun Project.sourceDir(path: String): String = projectDir.resolve(path).path

    private fun Project.dependencyNames(taskName: String): List<String> {
        val task: Task = tasks.named(taskName).get()
        return task.taskDependencies.getDependencies(task).map(Task::getName)
    }
}
