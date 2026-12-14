package com.javiersc.hubdle.project.config

import com.diffplug.gradle.spotless.SpotlessTask
import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import java.io.File
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.kotlin.dsl.named
import org.gradle.language.base.plugins.LifecycleBasePlugin.CHECK_TASK_NAME

internal class FormatTest : GradleProjectTest() {

    @Test
    fun `format tasks 1`() {
        gradleProjectTest(name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.format()
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.jvm() }
            }

            project.evaluate()

            pluginManager.hasPlugin("com.diffplug.spotless").shouldBeTrue()

            dependencyNames(CHECK_TASK_NAME).shouldContain("checkFormat")
            dependencyNames("checkFormat")
                .shouldContainExactlyInAnyOrder("spotlessCheck", "checkKotlinFormat")
            dependencyNames("checkKotlinFormat")
                .shouldContainExactlyInAnyOrder("spotlessKotlinCheck")

            dependencyNames("applyFormat")
                .shouldContainExactlyInAnyOrder("spotlessApply", "applyKotlinFormat")
            dependencyNames("applyKotlinFormat")
                .shouldContainExactlyInAnyOrder("spotlessKotlinApply")
        }
    }

    @Test
    fun `format targets 1`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.format { format -> format.ktfmtVersion(KTFMT_VERSION) }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.jvm() }
            }

            project.evaluate()

            val spotlessKotlinTask: SpotlessTask = tasks.named<SpotlessTask>("spotlessKotlin").get()
            val targets: List<String> =
                spotlessKotlinTask.target.files.map { file ->
                    file.relativeTo(projectDir).invariantSeparatorsPath
                }
            targets.shouldContainExactlyInAnyOrder(
                "main/kotlin/Format.kt",
                "main/kotlin/sub/Format.kt",
            )

            // LF line endings on any OS
            val formatFile: File = projectDir.resolve("main/kotlin/Format.kt")
            spotlessKotlinTask.lineEndingsPolicy.get().getEndingFor(formatFile).shouldBe("\n")
        }
    }

    private fun Project.dependencyNames(taskName: String): List<String> {
        val task: Task = tasks.named(taskName).get()
        return task.taskDependencies.getDependencies(task).map(Task::getName)
    }

    private companion object {
        const val SANDBOX_PATH: String = "config/format/sandbox"
        const val KTFMT_VERSION: String = "0.64"
    }
}
