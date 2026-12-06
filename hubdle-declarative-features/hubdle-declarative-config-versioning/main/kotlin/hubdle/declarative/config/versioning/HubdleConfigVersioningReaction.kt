package hubdle.declarative.config.versioning

import hubdle.declarative.config.versioning.dsl.HubdleConfigVersioning
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleConfigVersioningReaction : Reaction<HubdleConfigVersioning, Project> {

    override fun on(data: HubdleConfigVersioning, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
        }
    }

    companion object {
        const val NAME: String = "versioning"
        const val PATH: String = "hubdle.config.versioning"
    }
}
