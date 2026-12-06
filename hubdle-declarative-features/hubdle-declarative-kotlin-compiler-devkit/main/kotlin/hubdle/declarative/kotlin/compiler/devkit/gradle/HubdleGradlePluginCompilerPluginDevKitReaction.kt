package hubdle.declarative.kotlin.compiler.devkit.gradle

import hubdle.declarative.gradle.isHubdleGradlePluginEnabled
import hubdle.declarative.kotlin.compiler.devkit.checkDevKitSettingsPlugin
import hubdle.declarative.kotlin.compiler.devkit.configurePropertiesOptions
import hubdle.declarative.kotlin.compiler.devkit.dsl.HubdleGradlePluginCompilerPluginDevKit
import hubdle.declarative.kotlin.compiler.devkit.dsl.HubdleKotlinCompilerIdeaVersions
import hubdle.platform.isFeatureEnabled
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.compiler.plugin.devkit.GradlePluginConfigExtension

internal class HubdleGradlePluginCompilerPluginDevKitReaction :
    Reaction<HubdleGradlePluginCompilerPluginDevKit, Project> {

    override fun on(
        data: HubdleGradlePluginCompilerPluginDevKit,
        project: Project,
        scope: ReactionScope,
    ) {
        val isEnabled: Boolean =
            project.isFeatureEnabled(
                feature = data,
                path = PATH,
                parentEnabled = scope.isHubdleGradlePluginEnabled(project),
            )
        if (isEnabled) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.checkDevKitSettingsPlugin()
            project.pluginManager.apply(DEVKIT_GRADLE_PLUGIN_PLUGIN_ID)
            val devKit: GradlePluginConfigExtension =
                project.extensions.getByType(GradlePluginConfigExtension::class.java)
            devKit.configurePropertiesOptions(
                project = project,
                cliVersions = data.cliVersions(),
                ideaVersions = project.provider<HubdleKotlinCompilerIdeaVersions> { null },
                testAgainst = data.testAgainst(),
                useLatestDev = data.useLatestDev(),
                useLatestBootstrap = data.useLatestBootstrap(),
                defaultTestVersion = data.defaultTestVersion(),
                companionLibraries = data.companionLibraries(),
                pluginId = data.pluginId(),
                generatedClassesPackage = data.generatedClassesPackage(),
            )
            val compilerPlugin: String? = data.compilerPlugin().orNull
            if (compilerPlugin != null) {
                if (compilerPlugin.startsWith(":")) {
                    devKit.compilerPlugin(project.project(compilerPlugin))
                } else {
                    devKit.compilerPlugin(compilerPlugin)
                }
                project.logLifecycle(data, NAME) {
                    "Project '${project.path}' applies the compiler plugin '$compilerPlugin'"
                }
            }
        }
    }

    companion object {
        const val NAME: String = "compilerPluginDevKit"
        const val PATH: String = "hubdle.gradle.plugin.compilerPluginDevKit"
        private const val DEVKIT_GRADLE_PLUGIN_PLUGIN_ID: String =
            "org.jetbrains.kotlin.compiler.plugin.devkit.gradle-plugin"
    }
}
