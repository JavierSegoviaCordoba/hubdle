package com.javiersc.hubdle.project.config.install.preCommits

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.config.install.pre.commits.tasks.InstallPreCommitTask
import com.javiersc.hubdle.project.extensions.config.install.pre.commits.tasks.WriteFilePreCommitTask
import hubdle
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldContainOnly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.kotlin.dsl.named

internal class PreCommitsTest : GradleProjectTest() {

    @Test
    fun `all projects all pre-commits enabled 1`() {
        gradleProjectTest(name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.install { install ->
                        install.preCommits { preCommits ->
                            preCommits.tests.set(true)
                            preCommits.applyFormat.set(true)
                            preCommits.assemble.set(true)
                            preCommits.checkAnalysis.set(true)
                            preCommits.checkFormat.set(true)
                            preCommits.checkKotlinAbi.set(true)
                            preCommits.updateKotlinAbi.set(true)
                        }
                    }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
            }

            project.evaluate()

            val installPreCommitTasks: List<InstallPreCommitTask> = installPreCommitTasks
            installPreCommitTasks
                .map(InstallPreCommitTask::getName)
                .shouldContainExactlyInAnyOrder(
                    "installTestsPreCommit",
                    "installApplyFormatPreCommit",
                    "installAssemblePreCommit",
                    "installCheckAnalysisPreCommit",
                    "installCheckFormatPreCommit",
                    "installCheckKotlinAbiPreCommit",
                    "installUpdateKotlinAbiPreCommit",
                )
            installPreCommitTasks.shouldBeFinalizedByWriteFilePreCommit()

            installPreCommits(installPreCommitTasks)

            val preCommitLines: List<String> = preCommitLines
            preCommitLines.shouldHaveSize(22)
            preCommitLines.first().shouldBe("#!/bin/bash")
            preCommitLines.gradlewLines.shouldContainExactlyInAnyOrder(
                "./gradlew tests",
                "./gradlew applyFormat",
                "./gradlew assemble",
                "./gradlew checkAnalysis",
                "./gradlew checkFormat",
                "./gradlew checkKotlinAbi",
                "./gradlew updateKotlinAbi",
            )
        }
    }

    @Test
    fun `all projects all pre-commits enabled except checkKotlinAbi 1`() {
        gradleProjectTest(name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.install { install ->
                        install.preCommits { preCommits ->
                            preCommits.tests.set(true)
                            preCommits.applyFormat.set(true)
                            preCommits.assemble.set(true)
                            preCommits.checkAnalysis.set(true)
                            preCommits.checkKotlinAbi.set(false)
                        }
                    }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
            }

            project.evaluate()

            val installPreCommitTasks: List<InstallPreCommitTask> = installPreCommitTasks
            installPreCommitTasks
                .map(InstallPreCommitTask::getName)
                .shouldContainExactlyInAnyOrder(
                    "installTestsPreCommit",
                    "installApplyFormatPreCommit",
                    "installAssemblePreCommit",
                    "installCheckAnalysisPreCommit",
                )
            installPreCommitTasks.shouldBeFinalizedByWriteFilePreCommit()

            installPreCommits(installPreCommitTasks)

            val preCommitLines: List<String> = preCommitLines
            preCommitLines.shouldHaveSize(13)
            preCommitLines.first().shouldBe("#!/bin/bash")
            preCommitLines.gradlewLines.shouldContainExactlyInAnyOrder(
                "./gradlew tests",
                "./gradlew applyFormat",
                "./gradlew assemble",
                "./gradlew checkAnalysis",
            )
        }
    }

    private val Project.installPreCommitTasks: List<InstallPreCommitTask>
        get() {
            val installPreCommitTask: InstallPreCommitTask =
                tasks.named<InstallPreCommitTask>(InstallPreCommitTask.NAME).get()
            return installPreCommitTask.taskDependencies
                .getDependencies(installPreCommitTask)
                .filterIsInstance<InstallPreCommitTask>()
        }

    private fun List<InstallPreCommitTask>.shouldBeFinalizedByWriteFilePreCommit() {
        for (task in this) {
            val finalizers: List<String> = task.finalizedBy.getDependencies(task).map(Task::getName)
            finalizers.shouldContainOnly(WriteFilePreCommitTask.NAME)
        }
    }

    private fun Project.installPreCommits(installPreCommitTasks: List<InstallPreCommitTask>) {
        for (task in installPreCommitTasks) {
            task.preCommitOutputDir.mkdirs()
            task.install()
        }
        tasks.named<WriteFilePreCommitTask>(WriteFilePreCommitTask.NAME).get().writeFile()
    }

    private val Project.preCommitLines: List<String>
        get() = layout.projectDirectory.file(".git/hooks/pre-commit").asFile.readLines()

    private val List<String>.gradlewLines: List<String>
        get() = filter { line -> line.startsWith("./gradlew") }
}
