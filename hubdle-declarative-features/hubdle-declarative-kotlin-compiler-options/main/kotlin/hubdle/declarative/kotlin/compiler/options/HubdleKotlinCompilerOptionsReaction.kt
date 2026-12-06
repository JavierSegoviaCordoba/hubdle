package hubdle.declarative.kotlin.compiler.options

import hubdle.declarative.kotlin.compiler.options.dsl.HubdleKotlinCompilerOptions
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinVersion
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

internal class HubdleKotlinCompilerOptionsReaction :
    Reaction<HubdleKotlinCompilerOptions, Project> {

    override fun on(data: HubdleKotlinCompilerOptions, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val apiVersion: KotlinVersion? =
                data.apiVersion().orNull?.let { version: String ->
                    KotlinVersion.fromVersion(version)
                }
            val languageVersion: KotlinVersion? =
                data.languageVersion().orNull?.let { version: String ->
                    KotlinVersion.fromVersion(version)
                }
            project.tasks.withType(KotlinCompilationTask::class.java).configureEach {
                task: KotlinCompilationTask<*> ->
                if (apiVersion != null) {
                    task.compilerOptions.apiVersion.set(apiVersion)
                    project.logLifecycle(data, NAME) {
                        "Task '${task.path}' uses the Kotlin API version '${apiVersion.version}'"
                    }
                }
                if (languageVersion != null) {
                    task.compilerOptions.languageVersion.set(languageVersion)
                    project.logLifecycle(data, NAME) {
                        "Task '${task.path}' uses the Kotlin language version " +
                            "'${languageVersion.version}'"
                    }
                }
            }
        }
    }

    companion object {
        const val NAME: String = "compilerOptions"
        const val PATH: String = "hubdle.kotlin.compilerOptions"
    }
}
