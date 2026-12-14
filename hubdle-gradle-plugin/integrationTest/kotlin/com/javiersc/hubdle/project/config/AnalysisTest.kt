package com.javiersc.hubdle.project.config

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.config.analysis.tools.GenerateHubdleDetektConfigTask
import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import hubdle
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.io.File
import kotlin.test.Test
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.the
import org.gradle.kotlin.dsl.withType

internal class AnalysisTest : GradleProjectTest() {

    @Test
    fun `detekt 1`() {
        gradleProjectTest(name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.analysis()
                    config.format { format -> format.isEnabled.set(false) }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.jvm() }
            }

            project.evaluate()

            pluginManager.hasPlugin("dev.detekt").shouldBeTrue()

            val detekt: DetektExtension = the<DetektExtension>()
            detekt.ignoreFailures.get().shouldBeTrue()
            detekt.buildUponDefaultConfig.get().shouldBeTrue()

            val generateConfig: GenerateHubdleDetektConfigTask =
                tasks
                    .named<GenerateHubdleDetektConfigTask>(GenerateHubdleDetektConfigTask.NAME)
                    .get()
            val configFile: File = generateConfig.configFile.get().asFile
            configFile
                .relativeTo(projectDir)
                .invariantSeparatorsPath
                .shouldBe("build/hubdle/detekt/detekt.yml")
            detekt.config.files.shouldContainExactly(configFile)
            generateConfig.config.get().shouldContain("PackageNaming")

            val detektTasks: List<Detekt> = tasks.withType<Detekt>().toList()
            detektTasks.shouldNotBeEmpty()
            for (task: Detekt in detektTasks) {
                task.reports.markdown.required.get().shouldBeTrue()
                task.reports.html.required.get().shouldBeTrue()
                task.reports.sarif.required.get().shouldBeTrue()
            }
        }
    }
}
