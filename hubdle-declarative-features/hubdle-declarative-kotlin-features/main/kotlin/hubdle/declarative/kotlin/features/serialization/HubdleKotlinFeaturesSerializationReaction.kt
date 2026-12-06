package hubdle.declarative.kotlin.features.serialization

import hubdle.declarative.kotlin.features.HubdleCatalogVersions.JETBRAINS_KOTLINX_SERIALIZATION
import hubdle.declarative.kotlin.features.HubdleCatalogVersions.SOFTWORK_KOTLINX_SERIALIZATION
import hubdle.declarative.kotlin.features.dsl.HubdleKotlinFeaturesSerialization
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

internal class HubdleKotlinFeaturesSerializationReaction :
    Reaction<HubdleKotlinFeaturesSerialization, Project> {

    override fun on(
        data: HubdleKotlinFeaturesSerialization,
        project: Project,
        scope: ReactionScope,
    ) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val dependencies: List<String> = buildList {
                add(SERIALIZATION_CORE)
                if (data.csv().get()) add(SERIALIZATION_CSV)
                if (data.flf().get()) add(SERIALIZATION_FLF)
                if (data.json().get()) add(SERIALIZATION_JSON)
            }
            project.withKotlin { _: KotlinProjectExtension ->
                project.pluginManager.apply(SERIALIZATION_PLUGIN_ID)
            }
            project.withKotlinSourceSets(Main, CommonMain) { sourceSet: KotlinSourceSet ->
                sourceSet.dependencies { handler: KotlinDependencyHandler ->
                    for (dependency: String in dependencies) handler.implementation(dependency)
                }
            }
        }
    }

    companion object {
        const val NAME: String = "serialization"
        const val PATH: String = "hubdle.kotlin.features.serialization"
        private const val SERIALIZATION_PLUGIN_ID: String =
            "org.jetbrains.kotlin.plugin.serialization"
        private const val KOTLINX_SERIALIZATION: String =
            "org.jetbrains.kotlinx:kotlinx-serialization"
        private const val SOFTWORK_SERIALIZATION: String = "app.softwork:kotlinx-serialization"
        private const val SERIALIZATION_CORE: String =
            "$KOTLINX_SERIALIZATION-core:$JETBRAINS_KOTLINX_SERIALIZATION"
        private const val SERIALIZATION_JSON: String =
            "$KOTLINX_SERIALIZATION-json:$JETBRAINS_KOTLINX_SERIALIZATION"
        private const val SERIALIZATION_CSV: String =
            "$SOFTWORK_SERIALIZATION-csv:$SOFTWORK_KOTLINX_SERIALIZATION"
        private const val SERIALIZATION_FLF: String =
            "$SOFTWORK_SERIALIZATION-flf:$SOFTWORK_KOTLINX_SERIALIZATION"
    }
}
