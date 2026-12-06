package hubdle.declarative.kotlin.features.compose

import hubdle.declarative.kotlin.features.HubdleCatalogVersions.ANDROIDX_ACTIVITY_COMPOSE
import hubdle.declarative.kotlin.features.dsl.HubdleKotlinFeaturesCompose
import hubdle.declarative.kotlin.features.withAndroid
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

internal class HubdleKotlinFeaturesComposeReaction :
    Reaction<HubdleKotlinFeaturesCompose, Project> {

    override fun on(data: HubdleKotlinFeaturesCompose, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.withKotlin { _: KotlinProjectExtension ->
                project.pluginManager.apply(COMPOSE_PLUGIN_ID)
                project.pluginManager.apply(KOTLIN_COMPOSE_PLUGIN_ID)
            }
            project.withAndroid {
                project.withKotlinSourceSets(Main) { sourceSet: KotlinSourceSet ->
                    sourceSet.dependencies { handler: KotlinDependencyHandler ->
                        handler.implementation(ACTIVITY_COMPOSE)
                    }
                }
            }
        }
    }

    companion object {
        const val NAME: String = "compose"
        const val PATH: String = "hubdle.kotlin.features.compose"
        const val KOTLIN_COMPOSE_PLUGIN_ID: String = "org.jetbrains.kotlin.plugin.compose"
        private const val COMPOSE_PLUGIN_ID: String = "org.jetbrains.compose"
        private const val ACTIVITY_COMPOSE: String =
            "androidx.activity:activity-compose:$ANDROIDX_ACTIVITY_COMPOSE"
    }
}
