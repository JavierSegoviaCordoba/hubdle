package com.javiersc.hubdle.project.config.documentation.api

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.HubdleExtension
import com.javiersc.hubdle.settings.configureDokkaAggregation
import hubdle
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldContainOnly
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.maps.shouldNotBeEmpty
import java.io.File
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.kotlin.dsl.the
import org.gradle.kotlin.dsl.withType
import org.gradle.testfixtures.ProjectBuilder
import org.jetbrains.dokka.gradle.DokkaExtension

internal class ApiTest : GradleProjectTest() {

    @Test
    fun `aggregation 1`() {
        gradleProjectTest(name = "sandbox-project") {
            val root: Project = this
            val library: Project = childProject(name = "library")
            val sample: Project = childProject(name = "sample")
            val projectPaths: List<String> = listOf(library.path, sample.path)

            root.configureHubdleProject(projectPaths) { hubdle ->
                hubdle.config { config -> config.documentation { docs -> docs.api() } }
            }
            library.configureHubdleProject(projectPaths) { hubdle ->
                hubdle.config { config -> config.documentation { docs -> docs.api() } }
                hubdle.kotlin { kotlin -> kotlin.jvm() }
            }
            sample.configureHubdleProject(projectPaths) { hubdle ->
                hubdle.kotlin { kotlin -> kotlin.jvm() }
            }

            for (project: Project in listOf(root, library, sample)) {
                project.pluginManager.hasPlugin("org.jetbrains.dokka").shouldBeTrue()
            }

            val aggregatedPaths: List<String> =
                root.configurations
                    .getByName("dokka")
                    .dependencies
                    .withType<ProjectDependency>()
                    .map(ProjectDependency::getPath)
            aggregatedPaths.shouldContainExactlyInAnyOrder(":library", ":sample")

            // Only the published source sets of the projects with `api()` are documented
            val librarySuppressions: Map<String, Boolean> = library.dokkaSuppressions
            librarySuppressions
                .filterKeys { name -> name == "main" }
                .values
                .shouldContainOnly(false)
            librarySuppressions.filterKeys { name -> name != "main" }.values.shouldContainOnly(true)
            librarySuppressions.keys.shouldContain("test")
            sample.dokkaSuppressions.values.shouldContainOnly(true)
        }
    }

    private fun Project.childProject(name: String): Project =
        ProjectBuilder.builder()
            .withName(name)
            .withParent(this)
            .withProjectDir(projectDir.resolve(name).apply(File::mkdirs))
            .build()

    private fun Project.configureHubdleProject(
        projectPaths: List<String>,
        config: (HubdleExtension) -> Unit,
    ) {
        configureDokkaAggregation(projectPaths)
        pluginManager.apply("com.javiersc.hubdle")
        hubdle { hubdle ->
            hubdle.config { config ->
                config.format { format -> format.isEnabled.set(false) }
                config.versioning { versioning -> versioning.isEnabled.set(false) }
            }
            config(hubdle)
        }
        evaluate()
    }

    private val Project.dokkaSuppressions: Map<String, Boolean>
        get() {
            val suppressions: Map<String, Boolean> =
                the<DokkaExtension>().dokkaSourceSets.associate { set ->
                    set.name to set.suppress.get()
                }
            suppressions.shouldNotBeEmpty()
            return suppressions
        }
}
