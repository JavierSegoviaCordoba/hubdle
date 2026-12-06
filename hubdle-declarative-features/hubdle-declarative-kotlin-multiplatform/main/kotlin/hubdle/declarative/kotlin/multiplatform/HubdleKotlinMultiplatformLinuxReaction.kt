package hubdle.declarative.kotlin.multiplatform

import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformLinux
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinMultiplatformLinuxReaction :
    Reaction<HubdleKotlinMultiplatformLinux, Project> {

    override fun on(data: HubdleKotlinMultiplatformLinux, project: Project, scope: ReactionScope) {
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
                            LINUX_ARM64 to data.linuxArm64(),
                            LINUX_X64 to data.linuxX64(),
                        ),
                )
            )
        }
    }

    companion object {
        const val NAME: String = "linux"
        const val PATH: String = "hubdle.kotlin.multiplatform.linux"
    }
}
