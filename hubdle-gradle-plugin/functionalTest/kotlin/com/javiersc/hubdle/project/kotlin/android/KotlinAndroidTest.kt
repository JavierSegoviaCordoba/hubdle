package com.javiersc.hubdle.project.kotlin.android

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import com.javiersc.hubdle.hubdle.gradle.plugin.HubdleGradlePluginProjectData.RootDirAbsolutePath
import com.javiersc.hubdle.project.fixtures.KotlinVersionEnv
import com.javiersc.hubdle.project.fixtures.KotlinVersionRegexOrEmptyOrNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.io.File
import kotlin.test.Test
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.TaskOutcome
import org.junit.jupiter.api.condition.EnabledIfSystemProperty

internal class KotlinAndroidTest : GradleTestKitTest() {

    @Test
    @EnabledIfSystemProperty(named = KotlinVersionEnv, matches = KotlinVersionRegexOrEmptyOrNull)
    fun `android library and application`() {
        gradleTestKitTest("kotlin/android/library-and-application") {
            val hubdleToml: File =
                projectDir.resolve("gradle/hubdle.libs.versions.toml").apply {
                    parentFile.mkdirs()
                }
            File(RootDirAbsolutePath)
                .resolve("gradle/hubdle.libs.versions.toml")
                .copyTo(target = hubdleToml, overwrite = true)

            withArgumentsFromTXT()

            val result: BuildResult = build()
            result.output.shouldContain("Isolated Projects is an incubating feature")
            for (task in compileTasks) result.outcome(task).shouldBe(TaskOutcome.SUCCESS)
            result.outcome(":library:testDebugUnitTest").shouldBe(TaskOutcome.SUCCESS)

            // The Compose compiler plugin transforms the composable functions
            projectDir
                .resolve("library/build")
                .walkTopDown()
                .single { it.path.endsWith("compileDebugKotlin${File.separator}classes") }
                .resolve("com/javiersc/sandbox/library/GreetingKt.class")
                .readText(Charsets.ISO_8859_1)
                .shouldContain("androidx/compose/runtime/Composer")

            build().output.shouldContain("Reusing configuration cache")
        }
    }

    private val compileTasks: List<String> =
        listOf(
            ":library:compileDebugKotlin",
            ":library:compileReleaseKotlin",
            ":library:compileDebugUnitTestKotlin",
            ":app:compileDebugKotlin",
            ":app:compileReleaseKotlin",
        )

    private fun BuildResult.outcome(task: String): TaskOutcome =
        task(task).shouldNotBeNull().outcome
}
