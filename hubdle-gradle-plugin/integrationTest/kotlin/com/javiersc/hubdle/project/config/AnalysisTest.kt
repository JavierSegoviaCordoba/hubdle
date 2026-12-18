package com.javiersc.hubdle.project.config

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.config.analysis.tools.GenerateHubdleDetektConfigTask
import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import hubdle
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.maps.shouldNotContainKey
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldEndWith
import java.io.File
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.the
import org.gradle.kotlin.dsl.withType
import org.sonarqube.gradle.SonarTask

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

    @Test
    fun `sonar coverage report 1`() {
        sonarProperties(withKoverReport = true)
            .getValue(SonarCoverageKey)
            .replace('\\', '/')
            .shouldEndWith("/build/reports/kover/report.xml")
    }

    @Test
    fun `sonar without coverage report 1`() {
        sonarProperties(withKoverReport = false).shouldNotContainKey(SonarCoverageKey)
    }

    @Test
    fun `sonar analyses the test fixtures as tests`() {
        gradleProjectTest(name = "sandbox-project") {
            createDirs("main/kotlin", "testFixtures/kotlin", "test/kotlin")
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.analysis { analysis -> analysis.detekt.isEnabled.set(false) }
                    config.format { format -> format.isEnabled.set(false) }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.jvm { jvm -> jvm.testFixtures() } }
            }

            project.evaluate()

            val properties: Map<String, String> = sonarProperties()
            sonarDirs(properties, "sonar.sources").shouldContainExactly("main/kotlin")
            sonarDirs(properties, "sonar.tests")
                .shouldContainExactlyInAnyOrder("testFixtures/kotlin", "test/kotlin")
        }
    }

    @Test
    fun `sonar analyses the DevKit test fixtures and test generators as tests`() {
        gradleProjectTest(sandboxPath = DevKitSandboxPath, name = "sandbox-project") {
            createDirs(
                "common/main/kotlin",
                "common/testFixtures/kotlin",
                "common/generateTests/kotlin",
                "common/test/kotlin",
            )
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.analysis { analysis -> analysis.detekt.isEnabled.set(false) }
                    config.format { format -> format.isEnabled.set(false) }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin ->
                    kotlin.compilerLibrary { compilerLibrary -> compilerLibrary.generateTests() }
                }
            }

            project.evaluate()

            val properties: Map<String, String> = sonarProperties()
            sonarDirs(properties, "sonar.sources").shouldContainExactly("common/main/kotlin")
            sonarDirs(properties, "sonar.tests")
                .shouldContainExactlyInAnyOrder(
                    "common/testFixtures/kotlin",
                    "common/generateTests/kotlin",
                    "common/test/kotlin",
                )
        }
    }

    private fun Project.createDirs(vararg dirs: String) {
        for (dir: String in dirs) projectDir.resolve(dir).mkdirs()
    }

    private fun Project.sonarProperties(): Map<String, String> {
        pluginManager.hasPlugin("org.sonarqube").shouldBeTrue()
        return tasks.named<SonarTask>("sonar").get().properties.get()
    }

    /** The directories of a Sonar property, relative to the project directory. */
    private fun Project.sonarDirs(properties: Map<String, String>, key: String): List<String> =
        properties.getValue(key).split(',').filter(String::isNotBlank).map { dir ->
            File(dir.trim()).relativeTo(projectDir).invariantSeparatorsPath
        }

    /**
     * The Kover settings plugin registers `koverXmlReport` in the root project when the coverage is
     * enabled, and a settings plugin can't be applied here, so a task with its name stands in.
     */
    private fun sonarProperties(withKoverReport: Boolean): Map<String, String> {
        var properties: Map<String, String> = emptyMap()
        gradleProjectTest(name = "sandbox-project") {
            if (withKoverReport) tasks.register("koverXmlReport")
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.analysis { analysis -> analysis.detekt.isEnabled.set(false) }
                    config.format { format -> format.isEnabled.set(false) }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.jvm() }
            }

            project.evaluate()

            properties = sonarProperties()
        }
        return properties
    }

    private companion object {
        const val SonarCoverageKey: String = "sonar.coverage.jacoco.aggregateXmlReportPaths"
        const val DevKitSandboxPath: String = "kotlin/compiler/devkit/k250"
    }
}
