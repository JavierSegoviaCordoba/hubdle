package hubdle.declarative.kotlin.multiplatform.apple

import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformWatchos
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinMultiplatformWatchosReaction :
    Reaction<HubdleKotlinMultiplatformWatchos, Project> {

    override fun on(
        data: HubdleKotlinMultiplatformWatchos,
        project: Project,
        scope: ReactionScope,
    ) {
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
                            WATCHOS_ARM64 to data.watchosArm64(),
                            WATCHOS_DEVICE_ARM64 to data.watchosDeviceArm64(),
                            WATCHOS_SIMULATOR_ARM64 to data.watchosSimulatorArm64(),
                        ),
                )
            )
        }
    }

    companion object {
        const val NAME: String = "watchos"
        const val PATH: String = "hubdle.kotlin.multiplatform.apple.watchos"
    }
}
