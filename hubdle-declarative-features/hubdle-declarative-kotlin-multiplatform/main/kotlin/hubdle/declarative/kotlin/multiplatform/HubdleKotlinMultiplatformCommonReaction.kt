package hubdle.declarative.kotlin.multiplatform

import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformCommon
import hubdle.platform.KotlinSourceSetNames.CommonMain
import hubdle.platform.KotlinSourceSetNames.CommonTest
import hubdle.platform.configureDependencies
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal class HubdleKotlinMultiplatformCommonReaction :
    Reaction<HubdleKotlinMultiplatformCommon, Project> {

    override fun on(data: HubdleKotlinMultiplatformCommon, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.pluginManager.withPlugin(KOTLIN_MULTIPLATFORM_PLUGIN_ID) { _: AppliedPlugin ->
                val kotlin: KotlinMultiplatformExtension =
                    project.extensions.getByType(KotlinMultiplatformExtension::class.java)
                kotlin.sourceSets.named(CommonMain).configure { sourceSet: KotlinSourceSet ->
                    sourceSet.configureDependencies(data.main())
                }
                kotlin.sourceSets.named(CommonTest).configure { sourceSet: KotlinSourceSet ->
                    sourceSet.configureDependencies(data.test())
                }
            }
        }
    }

    companion object {
        const val NAME: String = "common"
        const val PATH: String = "hubdle.kotlin.multiplatform.common"
        private const val KOTLIN_MULTIPLATFORM_PLUGIN_ID: String =
            "org.jetbrains.kotlin.multiplatform"
    }
}
