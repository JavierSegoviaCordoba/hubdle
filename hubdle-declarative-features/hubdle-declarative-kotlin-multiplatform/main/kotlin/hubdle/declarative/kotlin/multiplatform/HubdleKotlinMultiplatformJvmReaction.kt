package hubdle.declarative.kotlin.multiplatform

import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformJvm
import hubdle.platform.configureDependencies
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal class HubdleKotlinMultiplatformJvmReaction :
    Reaction<HubdleKotlinMultiplatformJvm, Project> {

    override fun on(data: HubdleKotlinMultiplatformJvm, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.pluginManager.withPlugin(KOTLIN_MULTIPLATFORM_PLUGIN_ID) { _: AppliedPlugin ->
                val kotlin: KotlinMultiplatformExtension =
                    project.extensions.getByType(KotlinMultiplatformExtension::class.java)
                kotlin.jvm()
                kotlin.sourceSets.named(JVM_MAIN).configure { sourceSet: KotlinSourceSet ->
                    sourceSet.configureDependencies(data.main())
                }
                kotlin.sourceSets.named(JVM_TEST).configure { sourceSet: KotlinSourceSet ->
                    sourceSet.configureDependencies(data.test())
                }
            }
        }
    }

    companion object {
        const val NAME: String = "jvm"
        const val PATH: String = "hubdle.kotlin.multiplatform.jvm"
        private const val KOTLIN_MULTIPLATFORM_PLUGIN_ID: String =
            "org.jetbrains.kotlin.multiplatform"
        private const val JVM_MAIN: String = "jvmMain"
        private const val JVM_TEST: String = "jvmTest"
    }
}
