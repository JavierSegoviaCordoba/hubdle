package hubdle.declarative.gradle

import hubdle.declarative.gradle.dsl.HubdleGradle
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleGradleReaction : Reaction<HubdleGradle, Project> {

    override fun on(data: HubdleGradle, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
        }
    }

    companion object {
        const val NAME: String = "gradle"
        const val PATH: String = "hubdle.gradle"
    }
}
