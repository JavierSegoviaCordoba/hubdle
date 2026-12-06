package hubdle.declarative.kotlin.multiplatform

import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatform
import hubdle.platform.KotlinSourceSetNames.CommonTest
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.file.Directory
import org.gradle.api.provider.Provider
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinDependencyHandler
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet
import org.jetbrains.kotlin.gradle.plugin.KotlinTarget

internal class HubdleKotlinMultiplatformReaction : Reaction<HubdleKotlinMultiplatform, Project> {

    override fun on(data: HubdleKotlinMultiplatform, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.pluginManager.apply(KOTLIN_MULTIPLATFORM_PLUGIN_ID)
            val kotlin: KotlinMultiplatformExtension =
                project.extensions.getByType(KotlinMultiplatformExtension::class.java)
            kotlin.applyDefaultHierarchyTemplate()
            project.configureSourceSets(kotlin)
            project.configureTestDependencies(kotlin)
        }
    }

    private fun Project.configureSourceSets(kotlin: KotlinMultiplatformExtension) {
        kotlin.sourceSets.configureEach { sourceSet: KotlinSourceSet ->
            val directory: Provider<String> = provider {
                sourceSetDirectory(sourceSet.name, kotlin.targetNames())
            }
            sourceSet.kotlin.setSrcDirs(sourceDirectories(directory, KOTLIN))
            sourceSet.resources.setSrcDirs(sourceDirectories(directory, RESOURCES))
        }
    }

    private fun Project.sourceDirectories(
        directory: Provider<String>,
        type: String,
    ): List<Provider<Directory>> =
        listOf(
            directory.map { name: String -> layout.projectDirectory.dir("$name/$type") },
            layout.buildDirectory.flatMap { build: Directory ->
                directory.map { name: String -> build.dir("$GENERATED/$name/$type") }
            },
        )

    private fun KotlinMultiplatformExtension.targetNames(): Set<String> =
        HUBDLE_TARGETS + targets.map(KotlinTarget::getName)

    private fun Project.configureTestDependencies(kotlin: KotlinMultiplatformExtension) {
        kotlin.sourceSets.named(CommonTest).configure { sourceSet: KotlinSourceSet ->
            sourceSet.dependencies { handler: KotlinDependencyHandler ->
                handler.implementation(KOTLIN_TEST)
                handler.implementation(KOTLIN_TEST_ANNOTATIONS_COMMON)
            }
        }
    }

    companion object {
        const val NAME: String = "multiplatform"
        const val PATH: String = "hubdle.kotlin.multiplatform"
        private const val KOTLIN_MULTIPLATFORM_PLUGIN_ID: String =
            "org.jetbrains.kotlin.multiplatform"
        private const val KOTLIN_TEST: String = "org.jetbrains.kotlin:kotlin-test"
        private const val KOTLIN_TEST_ANNOTATIONS_COMMON: String =
            "org.jetbrains.kotlin:kotlin-test-annotations-common"
        private const val GENERATED: String = "generated"
        private const val KOTLIN: String = "kotlin"
        private const val RESOURCES: String = "resources"
    }
}
