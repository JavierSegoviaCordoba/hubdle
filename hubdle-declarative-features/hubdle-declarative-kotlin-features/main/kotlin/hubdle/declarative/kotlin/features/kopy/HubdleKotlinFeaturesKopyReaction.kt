package hubdle.declarative.kotlin.features.kopy

import com.javiersc.kotlin.kopy.args.KopyCopyFunctions
import com.javiersc.kotlin.kopy.args.KopyVisibility
import com.javiersc.kotlin.kopy.gradle.plugin.KopyExtension
import hubdle.declarative.kotlin.features.dsl.HubdleKotlinFeaturesKopy
import hubdle.declarative.kotlin.features.dsl.KopyCopyFunction
import hubdle.declarative.kotlin.features.dsl.KopyVisibility as KopyVisibilityData
import hubdle.platform.logLifecycle
import hubdle.platform.withKotlin
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension

internal class HubdleKotlinFeaturesKopyReaction : Reaction<HubdleKotlinFeaturesKopy, Project> {

    override fun on(data: HubdleKotlinFeaturesKopy, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val functions: List<KopyCopyFunctions> =
                data.functions().orNull?.map { function: KopyCopyFunction ->
                    function.toKopyCopyFunctions()
                } ?: KopyCopyFunctions.entries
            val visibility: KopyVisibility = data.visibility().get().toKopyVisibility()
            project.withKotlin { _: KotlinProjectExtension ->
                project.pluginManager.apply(KOPY_PLUGIN_ID)
                project.pluginManager.apply(ATOMICFU_PLUGIN_ID)
            }
            project.pluginManager.withPlugin(KOPY_PLUGIN_ID) { _: AppliedPlugin ->
                project.extensions.configure(KopyExtension::class.java) { kopy: KopyExtension ->
                    kopy.copyFunctions.set(functions)
                    kopy.visibility.set(visibility)
                }
                project.logLifecycle(data, NAME) {
                    "Project '${project.path}' generates the Kopy functions " +
                        "'${KopyCopyFunctions.asString(functions)}' with the visibility " +
                        "'${visibility.value}'"
                }
            }
        }
    }

    companion object {
        const val NAME: String = "kopy"
        const val PATH: String = "hubdle.kotlin.features.kopy"
        private const val KOPY_PLUGIN_ID: String = "com.javiersc.kotlin.kopy"
        private const val ATOMICFU_PLUGIN_ID: String = "org.jetbrains.kotlin.plugin.atomicfu"
    }
}

private fun KopyCopyFunction.toKopyCopyFunctions(): KopyCopyFunctions =
    when (this) {
        KopyCopyFunction.copy -> KopyCopyFunctions.Copy
        KopyCopyFunction.invoke -> KopyCopyFunctions.Invoke
    }

private fun KopyVisibilityData.toKopyVisibility(): KopyVisibility =
    when (this) {
        KopyVisibilityData.auto -> KopyVisibility.Auto
        KopyVisibilityData.public_ -> KopyVisibility.Public
        KopyVisibilityData.internal -> KopyVisibility.Internal
        KopyVisibilityData.protected_ -> KopyVisibility.Protected
        KopyVisibilityData.private_ -> KopyVisibility.Private
    }
