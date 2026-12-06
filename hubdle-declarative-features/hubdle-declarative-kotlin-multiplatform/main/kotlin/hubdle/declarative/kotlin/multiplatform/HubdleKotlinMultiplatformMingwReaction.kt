package hubdle.declarative.kotlin.multiplatform

import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformMingw
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinMultiplatformMingwReaction :
    Reaction<HubdleKotlinMultiplatformMingw, Project> {

    override fun on(data: HubdleKotlinMultiplatformMingw, project: Project, scope: ReactionScope) {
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
                            MINGW_X64 to data.mingwX64(),
                        ),
                )
            )
        }
    }

    companion object {
        const val NAME: String = "mingw"
        const val PATH: String = "hubdle.kotlin.multiplatform.mingw"
    }
}
