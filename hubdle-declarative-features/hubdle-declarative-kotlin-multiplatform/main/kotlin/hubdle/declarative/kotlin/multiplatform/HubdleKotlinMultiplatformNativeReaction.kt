package hubdle.declarative.kotlin.multiplatform

import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformNative
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal class HubdleKotlinMultiplatformNativeReaction :
    Reaction<HubdleKotlinMultiplatformNative, Project> {

    override fun on(data: HubdleKotlinMultiplatformNative, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.withKotlinMultiplatform { kotlin: KotlinMultiplatformExtension ->
                if (data.allEnabled().get()) {
                    for (target: NativeTarget in NATIVE_TARGETS) target.create(kotlin)
                }
                kotlin.configureSourceSetDependencies(NAME, data.main(), data.test())
            }
        }
    }

    companion object {
        const val NAME: String = "native"
        const val PATH: String = "hubdle.kotlin.multiplatform.native"
    }
}
