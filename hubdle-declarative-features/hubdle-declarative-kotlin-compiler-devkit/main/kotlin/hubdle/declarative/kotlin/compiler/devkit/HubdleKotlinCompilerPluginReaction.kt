package hubdle.declarative.kotlin.compiler.devkit

import hubdle.declarative.kotlin.compiler.devkit.dsl.HubdleKotlinCompilerPlugin
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.compiler.plugin.devkit.DevKitCompilerConfigExtension

internal class HubdleKotlinCompilerPluginReaction : Reaction<HubdleKotlinCompilerPlugin, Project> {

    override fun on(data: HubdleKotlinCompilerPlugin, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val devKit: DevKitCompilerConfigExtension =
                project.configureDevKit(
                    pluginId = DEVKIT_COMPILER_PLUGIN_PLUGIN_ID,
                    options = data.toDevKitOptions(),
                ) { message: String ->
                    project.logLifecycle(data, NAME) { message }
                }
            val componentRegistrar: String? = data.componentRegistrar().orNull
            if (componentRegistrar != null) devKit.componentRegistrar.set(componentRegistrar)
            val commandLineProcessor: String? = data.commandLineProcessor().orNull
            if (commandLineProcessor != null) devKit.commandLineProcessor.set(commandLineProcessor)
            val classLoaderId: String? = data.classLoaderId().orNull
            if (classLoaderId != null) devKit.classLoaderId.set(classLoaderId)
        }
    }

    companion object {
        const val NAME: String = "compilerPlugin"
        const val PATH: String = "hubdle.kotlin.compilerPlugin"
        private const val DEVKIT_COMPILER_PLUGIN_PLUGIN_ID: String =
            "org.jetbrains.kotlin.compiler.plugin.devkit.compiler-plugin"
    }
}
