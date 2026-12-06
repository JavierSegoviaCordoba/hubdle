package hubdle.declarative.config.analysis

import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import hubdle.declarative.config.analysis.dsl.HubdleConfigAnalysis
import hubdle.platform.logLifecycle
import hubdle.platform.withKotlin
import java.io.File
import org.gradle.api.Project
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal class HubdleConfigAnalysisReaction : Reaction<HubdleConfigAnalysis, Project> {

    override fun on(data: HubdleConfigAnalysis, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureDetekt(data)
        }
    }

    private fun Project.configureDetekt(data: HubdleConfigAnalysis) {
        pluginManager.apply(DETEKT_PLUGIN_ID)
        val generateConfig: TaskProvider<GenerateHubdleDetektConfigTask> =
            GenerateHubdleDetektConfigTask.register(this)
        extensions.configure(DetektExtension::class.java) { detekt: DetektExtension ->
            detekt.parallel.set(true)
            detekt.ignoreFailures.set(data.ignoreFailures())
            detekt.buildUponDefaultConfig.set(true)
            detekt.config.from(generateConfig.flatMap(GenerateHubdleDetektConfigTask::configFile))
            detekt.basePath.set(layout.projectDirectory)
        }
        withKotlin { kotlin: KotlinProjectExtension ->
            extensions.configure(DetektExtension::class.java) { detekt: DetektExtension ->
                detekt.source.setFrom(kotlinDirectories(kotlin))
            }
        }
        tasks.withType(Detekt::class.java).configureEach { detekt: Detekt ->
            val includes: List<String> = data.includes().orNull.orEmpty()
            if (includes.isNotEmpty()) detekt.setIncludes(includes)
            detekt.exclude(DEFAULT_EXCLUDES + data.excludes().orNull.orEmpty())
        }
    }

    private fun Project.kotlinDirectories(kotlin: KotlinProjectExtension): Provider<List<File>> =
        provider {
            val buildDir: File = layout.buildDirectory.asFile.get()
            kotlin.sourceSets
                .flatMap { sourceSet: KotlinSourceSet -> sourceSet.kotlin.srcDirs }
                .filter { directory: File -> directory.isDirectory }
                .filterNot { directory: File -> directory.startsWith(buildDir) }
        }

    companion object {
        const val NAME: String = "analysis"
        const val PATH: String = "hubdle.config.analysis"
        private const val DETEKT_PLUGIN_ID: String = "dev.detekt"
        private val DEFAULT_EXCLUDES: List<String> = listOf("**/build/**")
    }
}
