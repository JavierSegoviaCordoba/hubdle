package com.javiersc.hubdle.project.kotlin.multiplatform.features

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.HubdleKotlinMultiplatformFeaturesExtension
import hubdle
import io.github.takahirom.roborazzi.RoborazziExtension
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.tasks.testing.Test as TestTask
import org.gradle.kotlin.dsl.the

internal class KotlinMultiplatformRoborazziTest : GradleProjectTest() {

    @Test
    fun `check verifies the reference images by default`() {
        gradleProjectTest(name = "sandbox-project") {
            configureRoborazziSandbox { features ->
                features.compose()
                features.roborazzi()
            }
            checkDependencyNames().shouldContain("verifyRoborazziJvm")
        }
    }

    @Test
    fun `reference images are kept in the jvm test screenshots directory`() {
        gradleProjectTest(name = "sandbox-project") {
            configureRoborazziSandbox { features ->
                features.compose()
                features.roborazzi()
            }
            the<RoborazziExtension>()
                .outputDir
                .get()
                .asFile
                .shouldBe(projectDir.resolve("jvm/test/screenshots"))
            tasks
                .named("jvmTest", TestTask::class.java)
                .get()
                .systemProperties["roborazzi.record.filePathStrategy"]
                .shouldBe("relativePathFromRoborazziContextOutputDirectory")
        }
    }

    @Test
    fun `check does not verify the reference images without verify on check`() {
        gradleProjectTest(name = "sandbox-project") {
            configureRoborazziSandbox { features ->
                features.compose()
                features.roborazzi { roborazzi -> roborazzi.verifyOnCheck(false) }
            }
            checkDependencyNames().shouldNotContain("verifyRoborazziJvm")
        }
    }

    @Test
    fun `roborazzi requires compose`() {
        gradleProjectTest(name = "sandbox-project") {
            configureRoborazziSandbox { features -> features.roborazzi() }
            tasks.names.shouldNotContain("recordRoborazziJvm")
            checkDependencyNames().shouldNotContain("verifyRoborazziJvm")
        }
    }

    private fun Project.configureRoborazziSandbox(
        features: (HubdleKotlinMultiplatformFeaturesExtension) -> Unit
    ) {
        pluginManager.apply("com.javiersc.hubdle")
        hubdle { hubdle ->
            hubdle.config { config ->
                config.format { format -> format.isEnabled.set(false) }
                config.versioning { versioning -> versioning.isEnabled.set(false) }
            }
            hubdle.kotlin { kotlin ->
                kotlin.multiplatform { multiplatform ->
                    multiplatform.features(features)
                    multiplatform.jvm()
                }
            }
        }
        project.evaluate()
    }

    private fun Project.checkDependencyNames(): List<String> {
        val check: Task = tasks.named("check").get()
        return check.taskDependencies.getDependencies(check).map(Task::getName)
    }
}
