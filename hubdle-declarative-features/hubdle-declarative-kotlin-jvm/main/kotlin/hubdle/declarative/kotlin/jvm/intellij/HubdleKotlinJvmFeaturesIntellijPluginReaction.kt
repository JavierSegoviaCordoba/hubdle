package hubdle.declarative.kotlin.jvm.intellij

import hubdle.declarative.kotlin.jvm.dsl.HubdleKotlinJvmFeaturesIntellijPlugin
import hubdle.platform.IntellijPlugin
import hubdle.platform.configureIntellijPlugin
import hubdle.platform.intellijPlugin
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinJvmFeaturesIntellijPluginReaction :
    Reaction<HubdleKotlinJvmFeaturesIntellijPlugin, Project> {

    override fun on(
        data: HubdleKotlinJvmFeaturesIntellijPlugin,
        project: Project,
        scope: ReactionScope,
    ) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val plugin: IntellijPlugin =
                project.intellijPlugin(
                    sinceBuild = data.sinceBuild(),
                    version = data.version(),
                    token = data.token(),
                    jetbrainsMarketplaceCertificateChain =
                        data.jetbrainsMarketplaceCertificateChain(),
                    jetbrainsMarketplaceKey = data.jetbrainsMarketplaceKey(),
                    jetbrainsMarketplaceKeyPassphrase = data.jetbrainsMarketplaceKeyPassphrase(),
                )
            project.logLifecycle(data, NAME) {
                "Project '${project.path}' builds an IntelliJ plugin for IntelliJ IDEA " +
                    "'${plugin.version}' since build '${plugin.sinceBuild}'"
            }
            project.configureIntellijPlugin(plugin)
        }
    }

    companion object {
        const val NAME: String = "plugin"
        const val PATH: String = "hubdle.kotlin.jvm.features.intellij.plugin"
    }
}
