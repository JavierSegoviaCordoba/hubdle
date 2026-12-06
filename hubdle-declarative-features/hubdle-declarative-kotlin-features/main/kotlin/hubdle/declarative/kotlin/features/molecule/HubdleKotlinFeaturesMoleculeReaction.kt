package hubdle.declarative.kotlin.features.molecule

import hubdle.declarative.kotlin.features.HubdleCatalogVersions.CASH_MOLECULE
import hubdle.declarative.kotlin.features.compose.HubdleKotlinFeaturesComposeReaction.Companion.KOTLIN_COMPOSE_PLUGIN_ID
import hubdle.declarative.kotlin.features.dsl.HubdleKotlinFeaturesMolecule
import hubdle.platform.KotlinSourceSetNames.CommonMain
import hubdle.platform.KotlinSourceSetNames.Main
import hubdle.platform.logLifecycle
import hubdle.platform.withKotlin
import hubdle.platform.withKotlinSourceSets
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinDependencyHandler
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal class HubdleKotlinFeaturesMoleculeReaction :
    Reaction<HubdleKotlinFeaturesMolecule, Project> {

    override fun on(data: HubdleKotlinFeaturesMolecule, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.withKotlin { _: KotlinProjectExtension ->
                project.pluginManager.apply(KOTLIN_COMPOSE_PLUGIN_ID)
            }
            project.withKotlinSourceSets(Main, CommonMain) { sourceSet: KotlinSourceSet ->
                sourceSet.dependencies { handler: KotlinDependencyHandler ->
                    handler.implementation(MOLECULE_RUNTIME)
                }
            }
        }
    }

    companion object {
        const val NAME: String = "molecule"
        const val PATH: String = "hubdle.kotlin.features.molecule"
        private const val MOLECULE_RUNTIME: String =
            "app.cash.molecule:molecule-runtime:$CASH_MOLECULE"
    }
}
