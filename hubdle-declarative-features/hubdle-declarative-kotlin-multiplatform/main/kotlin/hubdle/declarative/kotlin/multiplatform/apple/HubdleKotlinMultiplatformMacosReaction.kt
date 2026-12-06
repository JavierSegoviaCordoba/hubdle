package hubdle.declarative.kotlin.multiplatform.apple

import hubdle.declarative.kotlin.multiplatform.MACOS_ARM64
import hubdle.declarative.kotlin.multiplatform.NativeGroup
import hubdle.declarative.kotlin.multiplatform.configureNativeGroup
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformMacos
import hubdle.declarative.kotlin.multiplatform.isMinimumTargetPerOs
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinMultiplatformMacosReaction :
    Reaction<HubdleKotlinMultiplatformMacos, Project> {

    override fun on(data: HubdleKotlinMultiplatformMacos, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.configureNativeGroup(
                NativeGroup(
                    feature = data,
                    name = NAME,
                    path = PATH,
                    allEnabled = data.allEnabled().get(),
                    minimumTargetPerOs = scope.isMinimumTargetPerOs(),
                    main = data.main(),
                    test = data.test(),
                    targets =
                        mapOf(
                            MACOS_ARM64 to data.macosArm64(),
                        ),
                )
            )
        }
    }

    companion object {
        const val NAME: String = "macos"
        const val PATH: String = "hubdle.kotlin.multiplatform.apple.macos"
    }
}
