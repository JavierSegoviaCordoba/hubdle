package com.javiersc.hubdle.project.kotlin.multiplatform.features

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import com.javiersc.hubdle.hubdle.gradle.plugin.HubdleGradlePluginProjectData.RootDirAbsolutePath
import com.javiersc.hubdle.project.fixtures.KotlinVersionEnv
import com.javiersc.hubdle.project.fixtures.KotlinVersionRegexOrEmptyOrNull
import io.kotest.matchers.file.shouldExist
import io.kotest.matchers.file.shouldNotExist
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.GradleRunner
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.condition.EnabledIfSystemProperty

/**
 * `compose()` in Kotlin Multiplatform: the Compose resources in `common/main/resources/compose`
 * generate the `Res` class the code compiles with, without being packaged as plain resources, and
 * the Android previews get `ui-tooling` only in the runtime classpath.
 */
internal class KotlinMultiplatformFeaturesComposeTest : GradleTestKitTest() {

    @Test
    @EnabledIfSystemProperty(named = KotlinVersionEnv, matches = KotlinVersionRegexOrEmptyOrNull)
    fun compose() {
        gradleTestKitTest("kotlin/multiplatform/features/compose") {
            copyHubdleCatalog()

            val build: BuildResult = gradlew("compileKotlinJvm", "jvmProcessResources", "--no-scan")
            build.outcome(":compileKotlinJvm").shouldBe(TaskOutcome.SUCCESS)
            projectDir
                .resolve(
                    "build/generated/compose/resourceGenerator/kotlin/commonMainResourceAccessors/" +
                        "com/example/compose/resources/String0.commonMain.kt"
                )
                .shouldExist()
            projectDir.resolve("build/processedResources/jvm/main/compose").shouldNotExist()

            for (configuration in listOf("androidRuntimeClasspath", "androidCompileClasspath")) {
                val dependencies: String =
                    gradlew("dependencies", "--configuration", configuration, "--no-scan").output
                if (configuration == "androidRuntimeClasspath") {
                    dependencies.shouldContain("androidx.compose.ui:ui-tooling:")
                } else {
                    dependencies.shouldNotContain("androidx.compose.ui:ui-tooling:")
                }
            }
        }
    }

    private fun GradleRunner.copyHubdleCatalog() {
        val hubdleTomlDestination: File =
            projectDir.resolve("gradle/hubdle.libs.versions.toml").apply {
                parentFile.mkdirs()
                createNewFile()
            }
        File(RootDirAbsolutePath)
            .resolve("gradle/hubdle.libs.versions.toml")
            .copyTo(target = hubdleTomlDestination, overwrite = true)
    }

    private fun BuildResult.outcome(task: String): TaskOutcome =
        task(task).shouldNotBeNull().outcome
}
