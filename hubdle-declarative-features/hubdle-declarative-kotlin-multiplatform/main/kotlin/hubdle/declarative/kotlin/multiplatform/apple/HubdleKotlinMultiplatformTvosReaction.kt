package hubdle.declarative.kotlin.multiplatform.apple

import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformTvos
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinMultiplatformTvosReaction :
    Reaction<HubdleKotlinMultiplatformTvos, Project> {

    override fun on(data: HubdleKotlinMultiplatformTvos, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.configureAppleGroup(
                AppleGroup(
                    feature = data,
                    name = NAME,
                    path = PATH,
                    allEnabled = data.allEnabled().get(),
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
