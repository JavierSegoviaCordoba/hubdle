package hubdle.declarative.config.documentation

import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentation
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleConfigDocumentationReaction : Reaction<HubdleConfigDocumentation, Project> {

    override fun on(data: HubdleConfigDocumentation, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
        }
    }

    companion object {
        const val NAME: String = "documentation"
        const val PATH: String = "hubdle.config.documentation"
    }
}
