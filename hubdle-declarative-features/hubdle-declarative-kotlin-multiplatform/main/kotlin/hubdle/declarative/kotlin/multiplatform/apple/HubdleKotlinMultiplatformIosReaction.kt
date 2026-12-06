package hubdle.declarative.kotlin.multiplatform.apple

import hubdle.declarative.kotlin.multiplatform.IOS_ARM64
import hubdle.declarative.kotlin.multiplatform.IOS_SIMULATOR_ARM64
import hubdle.declarative.kotlin.multiplatform.IOS_X64
import hubdle.declarative.kotlin.multiplatform.NativeGroup
import hubdle.declarative.kotlin.multiplatform.configureNativeGroup
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformIos
import hubdle.declarative.kotlin.multiplatform.isMinimumTargetPerOs
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinMultiplatformIosReaction :
    Reaction<HubdleKotlinMultiplatformIos, Project> {

    override fun on(data: HubdleKotlinMultiplatformIos, project: Project, scope: ReactionScope) {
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
                            IOS_ARM64 to data.iosArm64(),
                            IOS_SIMULATOR_ARM64 to data.iosSimulatorArm64(),
                            IOS_X64 to data.iosX64(),
                        ),
                )
            )
        }
    }

    companion object {
        const val NAME: String = "ios"
        const val PATH: String = "hubdle.kotlin.multiplatform.apple.ios"
    }
}
