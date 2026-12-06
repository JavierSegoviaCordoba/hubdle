package hubdle.declarative.kotlin.multiplatform.apple

import hubdle.declarative.kotlin.multiplatform.APPLE_TARGETS
import hubdle.declarative.kotlin.multiplatform.NativeTarget
import hubdle.declarative.kotlin.multiplatform.configureSourceSetDependencies
import hubdle.declarative.kotlin.multiplatform.createNativeTarget
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformApple
import hubdle.declarative.kotlin.multiplatform.isMinimumTargetPerOs
import hubdle.declarative.kotlin.multiplatform.withKotlinMultiplatform
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal class HubdleKotlinMultiplatformAppleReaction :
    Reaction<HubdleKotlinMultiplatformApple, Project> {

    override fun on(data: HubdleKotlinMultiplatformApple, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.withKotlinMultiplatform { kotlin: KotlinMultiplatformExtension ->
                if (data.allEnabled().get()) {
                    val minimumTargetPerOs: Boolean = scope.isMinimumTargetPerOs()
                    for (target: NativeTarget in APPLE_TARGETS) {
                        project.createNativeTarget(kotlin, target, minimumTargetPerOs)
                    }
                }
                kotlin.configureSourceSetDependencies(NAME, data.main(), data.test())
            }
        }
    }

    companion object {
        const val NAME: String = "apple"
        const val PATH: String = "hubdle.kotlin.multiplatform.apple"
    }
}
