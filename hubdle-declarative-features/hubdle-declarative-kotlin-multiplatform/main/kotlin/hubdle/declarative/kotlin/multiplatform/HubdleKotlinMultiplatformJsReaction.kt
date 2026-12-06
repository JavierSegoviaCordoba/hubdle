package hubdle.declarative.kotlin.multiplatform

import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformJs
import hubdle.platform.configureDependencies
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet
import org.jetbrains.kotlin.gradle.targets.js.dsl.KotlinJsTargetDsl

internal class HubdleKotlinMultiplatformJsReaction :
    Reaction<HubdleKotlinMultiplatformJs, Project> {

    override fun on(data: HubdleKotlinMultiplatformJs, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.pluginManager.withPlugin(KOTLIN_MULTIPLATFORM_PLUGIN_ID) { _: AppliedPlugin ->
                val kotlin: KotlinMultiplatformExtension =
                    project.extensions.getByType(KotlinMultiplatformExtension::class.java)
                val js: KotlinJsTargetDsl = kotlin.js()
                if (data.browser().get()) js.browser()
                if (data.nodejs().get()) js.nodejs()
                kotlin.sourceSets.named(JS_MAIN).configure { sourceSet: KotlinSourceSet ->
                    sourceSet.configureDependencies(data.main())
                }
                kotlin.sourceSets.named(JS_TEST).configure { sourceSet: KotlinSourceSet ->
                    sourceSet.configureDependencies(data.test())
                }
            }
        }
    }

    companion object {
        const val NAME: String = "js"
        const val PATH: String = "hubdle.kotlin.multiplatform.js"
        private const val KOTLIN_MULTIPLATFORM_PLUGIN_ID: String =
            "org.jetbrains.kotlin.multiplatform"
        private const val JS_MAIN: String = "jsMain"
        private const val JS_TEST: String = "jsTest"
    }
}
