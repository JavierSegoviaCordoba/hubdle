package hubdle.declarative.kotlin.features.atomicfu

import hubdle.declarative.kotlin.features.dsl.HubdleKotlinFeaturesAtomicfu
import hubdle.platform.logLifecycle
import hubdle.platform.withKotlin
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlinx.atomicfu.gradle.AtomicfuKotlinGradleSubplugin.AtomicfuKotlinGradleExtension

internal class HubdleKotlinFeaturesAtomicfuReaction :
    Reaction<HubdleKotlinFeaturesAtomicfu, Project> {

    override fun on(data: HubdleKotlinFeaturesAtomicfu, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val jsIrTransformation: Boolean = data.jsIrTransformation().get()
            val jvmIrTransformation: Boolean = data.jvmIrTransformation().get()
            val nativeIrTransformation: Boolean = data.nativeIrTransformation().get()
            project.withKotlin { _: KotlinProjectExtension ->
                project.pluginManager.apply(ATOMICFU_PLUGIN_ID)
            }
            project.pluginManager.withPlugin(ATOMICFU_PLUGIN_ID) { _: AppliedPlugin ->
                project.extensions.configure(AtomicfuKotlinGradleExtension::class.java) {
                    atomicfu: AtomicfuKotlinGradleExtension ->
                    atomicfu.isJsIrTransformationEnabled = jsIrTransformation
                    atomicfu.isJvmIrTransformationEnabled = jvmIrTransformation
                    atomicfu.isNativeIrTransformationEnabled = nativeIrTransformation
                }
                project.logLifecycle(data, NAME) {
                    "Project '${project.path}' transforms atomicfu with " +
                        "jsIrTransformation=$jsIrTransformation, " +
                        "jvmIrTransformation=$jvmIrTransformation, " +
                        "nativeIrTransformation=$nativeIrTransformation"
                }
            }
        }
    }

    companion object {
        const val NAME: String = "atomicfu"
        const val PATH: String = "hubdle.kotlin.features.atomicfu"
        private const val ATOMICFU_PLUGIN_ID: String = "org.jetbrains.kotlin.plugin.atomicfu"
    }
}
