package com.javiersc.hubdle.project.kotlin.multiplatform.features

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import com.javiersc.hubdle.hubdle.gradle.plugin.HubdleGradlePluginProjectData.RootDirAbsolutePath
import com.javiersc.hubdle.project.fixtures.KotlinVersionEnv
import com.javiersc.hubdle.project.fixtures.KotlinVersionRegexOrEmptyOrNull
import io.kotest.matchers.file.shouldExist
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.condition.EnabledIfSystemProperty

internal class KotlinMultiplatformFeaturesRoborazziTest : GradleTestKitTest() {

    @Test
    @EnabledIfSystemProperty(named = KotlinVersionEnv, matches = KotlinVersionRegexOrEmptyOrNull)
    fun roborazziRecordsAndVerifiesTheReferenceImages() {
        gradleTestKitTest("kotlin/multiplatform/features/roborazzi") {
            copyHubdleCatalog()
            val referenceImage: File = projectDir.resolve("jvm/test/screenshots/greeting/light.png")

            gradlew("recordRoborazziJvm", stacktrace(), "--no-scan")
                .task(":jvmTest")
                .shouldNotBeNull()
                .outcome
                .shouldBe(TaskOutcome.SUCCESS)
            referenceImage.shouldExist()

            gradlew("verifyRoborazziJvm", stacktrace(), "--no-scan")
                .task(":verifyRoborazziJvm")
                .shouldNotBeNull()
                .outcome
                .shouldBe(TaskOutcome.SUCCESS)
        }
    }

    @Test
    @EnabledIfSystemProperty(named = KotlinVersionEnv, matches = KotlinVersionRegexOrEmptyOrNull)
    fun roborazziRequiresCompose() {
        gradleTestKitTest("kotlin/multiplatform/features/roborazzi-without-compose") {
            copyHubdleCatalog()
            gradlew("tasks", "--all", "--no-scan").output.apply {
                shouldContain("jvmTest")
                shouldNotContain("recordRoborazzi")
            }
        }
    }

    private fun GradleRunner.copyHubdleCatalog() {
        val hubdleTomlDestination =
            projectDir.resolve("gradle/hubdle.libs.versions.toml").apply {
                parentFile.mkdirs()
                createNewFile()
            }
        File(RootDirAbsolutePath)
            .resolve("gradle/hubdle.libs.versions.toml")
            .copyTo(target = hubdleTomlDestination, overwrite = true)
    }
}
