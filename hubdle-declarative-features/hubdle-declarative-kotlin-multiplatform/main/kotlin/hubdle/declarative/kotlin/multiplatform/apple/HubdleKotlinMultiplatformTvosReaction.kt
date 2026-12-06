package hubdle.declarative.kotlin.multiplatform.apple

import hubdle.declarative.kotlin.multiplatform.NativeGroup
import hubdle.declarative.kotlin.multiplatform.TVOS_ARM64
import hubdle.declarative.kotlin.multiplatform.TVOS_SIMULATOR_ARM64
import hubdle.declarative.kotlin.multiplatform.configureNativeGroup
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformTvos
import hubdle.declarative.kotlin.multiplatform.isMinimumTargetPerOs
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinMultiplatformTvosReaction :
    Reaction<HubdleKotlinMultiplatformTvos, Project> {

    override fun on(data: HubdleKotlinMultiplatformTvos, project: Project, scope: ReactionScope) {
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
                            TVOS_ARM64 to data.tvosArm64(),
                            TVOS_SIMULATOR_ARM64 to data.tvosSimulatorArm64(),
                        ),
                )
            )
        }
    }

    companion object {
        const val NAME: String = "tvos"
        const val PATH: String = "hubdle.kotlin.multiplatform.apple.tvos"
    }
}
