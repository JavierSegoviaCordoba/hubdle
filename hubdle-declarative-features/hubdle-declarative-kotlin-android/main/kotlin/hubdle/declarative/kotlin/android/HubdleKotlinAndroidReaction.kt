package hubdle.declarative.kotlin.android

import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroid
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinAndroidReaction : Reaction<HubdleKotlinAndroid, Project> {

    override fun on(data: HubdleKotlinAndroid, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
        }
    }

    companion object {
        const val NAME: String = "android"
        const val PATH: String = "hubdle.kotlin.android"
    }
}
