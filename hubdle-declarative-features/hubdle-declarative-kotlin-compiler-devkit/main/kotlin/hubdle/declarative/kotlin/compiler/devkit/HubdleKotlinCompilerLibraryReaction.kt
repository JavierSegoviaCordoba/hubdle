package hubdle.declarative.kotlin.compiler.devkit

import hubdle.declarative.kotlin.compiler.devkit.dsl.HubdleKotlinCompilerLibrary
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinCompilerLibraryReaction :
    Reaction<HubdleKotlinCompilerLibrary, Project> {

    override fun on(data: HubdleKotlinCompilerLibrary, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureDevKit(
                pluginId = DEVKIT_COMPILER_LIBRARY_PLUGIN_ID,
                options = data.toDevKitOptions(),
            ) { message: String ->
                project.logLifecycle(data, NAME) { message }
            }
        }
    }

    companion object {
        const val NAME: String = "compilerLibrary"
        const val PATH: String = "hubdle.kotlin.compilerLibrary"
        private const val DEVKIT_COMPILER_LIBRARY_PLUGIN_ID: String =
            "org.jetbrains.kotlin.compiler.plugin.devkit.compiler-library"
    }
}
