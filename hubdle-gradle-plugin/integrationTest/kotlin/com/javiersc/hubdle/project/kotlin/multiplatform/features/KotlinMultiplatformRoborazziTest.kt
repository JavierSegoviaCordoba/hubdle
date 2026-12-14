package com.javiersc.hubdle.project.kotlin.multiplatform.features

import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.HubdleKotlinMultiplatformExtension
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.HubdleKotlinMultiplatformFeaturesExtension
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.RoborazziTarget
import hubdle
import io.github.takahirom.roborazzi.RoborazziExtension
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.collections.shouldNotContainAnyOf
import io.kotest.matchers.shouldBe
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.tasks.testing.Test as TestTask
import org.gradle.internal.os.OperatingSystem
import org.gradle.kotlin.dsl.the

internal class KotlinMultiplatformRoborazziTest : GradleProjectTest() {

    @Test
    fun `check verifies the reference images of every target by default`() {
        gradleProjectTest(name = "sandbox-project") {
            configureRoborazziSandbox(targets = allTargets) { features ->
                features.compose()
                features.roborazzi()
            }
            pluginManager.hasPlugin(ROBORAZZI_PLUGIN_ID).shouldBeTrue()
            tasks.names.shouldContainAll(VERIFY_JVM, VERIFY_ANDROID, VERIFY_IOS)
            val checkDependencies: List<String> = checkDependencyNames()
            checkDependencies.shouldContainAll(VERIFY_JVM, VERIFY_ANDROID)
            // The iOS tests only run on macOS
            (VERIFY_IOS in checkDependencies).shouldBe(OperatingSystem.current().isMacOsX)
        }
    }

    @Test
    fun `the reference images of each target are kept in its own screenshots directory`() {
        gradleProjectTest(name = "sandbox-project") {
            configureRoborazziSandbox(targets = allTargets) { features ->
                features.compose()
                features.roborazzi()
            }
            val roborazzi: RoborazziExtension = the()
            roborazzi.outputDir.get().asFile.shouldBe(projectDir.resolve("screenshots"))
            @OptIn(ExperimentalRoborazziApi::class)
            roborazzi.separateOutputDirs.get().shouldBeTrue()
            for (testTask in listOf("jvmTest", "testAndroidHostTest")) {
                tasks
                    .named(testTask, TestTask::class.java)
                    .get()
                    .systemProperties["roborazzi.record.filePathStrategy"]
                    .shouldBe("relativePathFromRoborazziContextOutputDirectory")
            }
        }
    }

    @Test
    fun `targets restricts the screenshot tests to the jvm target`() {
        gradleProjectTest(name = "sandbox-project") {
            configureRoborazziSandbox(targets = allTargets) { features ->
                features.compose()
                features.roborazzi { roborazzi -> roborazzi.targets(RoborazziTarget.Jvm) }
            }
            val checkDependencies: List<String> = checkDependencyNames()
            checkDependencies.shouldContain(VERIFY_JVM)
            checkDependencies.shouldNotContainAnyOf(VERIFY_ANDROID, VERIFY_IOS)
            // The Android host tests that Roborazzi needs on Android are not enabled
            tasks.names.shouldNotContainAnyOf("testAndroidHostTest", VERIFY_ANDROID)
        }
    }

    @Test
    fun `targets accepts several targets`() {
        gradleProjectTest(name = "sandbox-project") {
            configureRoborazziSandbox(targets = allTargets) { features ->
                features.compose()
                features.roborazzi { roborazzi ->
                    roborazzi.targets(RoborazziTarget.Jvm, RoborazziTarget.Android)
                }
            }
            val checkDependencies: List<String> = checkDependencyNames()
            checkDependencies.shouldContainAll(VERIFY_JVM, VERIFY_ANDROID)
            checkDependencies.shouldNotContain(VERIFY_IOS)
        }
    }

    @Test
    fun `only the targets the project has are wired`() {
        gradleProjectTest(name = "sandbox-project") {
            configureRoborazziSandbox(targets = { multiplatform -> multiplatform.jvm() }) { features
                ->
                features.compose()
                features.roborazzi()
            }
            checkDependencyNames().shouldContain(VERIFY_JVM)
            tasks.names.shouldNotContainAnyOf("testAndroidHostTest", VERIFY_ANDROID, VERIFY_IOS)
        }
    }

    @Test
    fun `check does not verify the reference images without verify on check`() {
        gradleProjectTest(name = "sandbox-project") {
            configureRoborazziSandbox(targets = allTargets) { features ->
                features.compose()
                features.roborazzi { roborazzi -> roborazzi.verifyOnCheck(false) }
            }
            checkDependencyNames().shouldNotContainAnyOf(VERIFY_JVM, VERIFY_ANDROID, VERIFY_IOS)
        }
    }

    @Test
    fun `roborazzi requires compose`() {
        gradleProjectTest(name = "sandbox-project") {
            configureRoborazziSandbox(targets = allTargets) { features -> features.roborazzi() }
            pluginManager.hasPlugin(ROBORAZZI_PLUGIN_ID).shouldBeFalse()
            tasks.names.shouldNotContain("recordRoborazziJvm")
            checkDependencyNames().shouldNotContain(VERIFY_JVM)
        }
    }

    @Test
    fun `roborazzi requires a supported target`() {
        gradleProjectTest(name = "sandbox-project") {
            configureRoborazziSandbox(
                targets = { multiplatform -> multiplatform.linux { linux -> linux.linuxX64() } }
            ) { features ->
                features.compose()
                features.roborazzi()
            }
            pluginManager.hasPlugin(ROBORAZZI_PLUGIN_ID).shouldBeFalse()
        }
    }

    private val allTargets: (HubdleKotlinMultiplatformExtension) -> Unit = { multiplatform ->
        multiplatform.android { android -> android.compileSdk.set(35) }
        multiplatform.apple { apple -> apple.ios { ios -> ios.iosSimulatorArm64() } }
        multiplatform.jvm()
    }

    private fun Project.configureRoborazziSandbox(
        targets: (HubdleKotlinMultiplatformExtension) -> Unit,
        features: (HubdleKotlinMultiplatformFeaturesExtension) -> Unit,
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
                    targets(multiplatform)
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

private const val ROBORAZZI_PLUGIN_ID = "io.github.takahirom.roborazzi"
private const val VERIFY_JVM = "verifyRoborazziJvm"
private const val VERIFY_ANDROID = "verifyRoborazziAndroidHostTest"
private const val VERIFY_IOS = "verifyRoborazziIosSimulatorArm64"
