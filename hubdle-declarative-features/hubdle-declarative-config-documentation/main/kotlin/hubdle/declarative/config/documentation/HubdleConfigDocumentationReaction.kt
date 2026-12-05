package hubdle.declarative.config.documentation

import hubdle.declarative.config.HubdleConfigReaction
import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentation
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

public class HubdleConfigDocumentationReaction : Reaction<HubdleConfigDocumentation, Project> {

    override fun on(data: HubdleConfigDocumentation, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
        }
    }

    public companion object {
        public const val NAME: String = "documentation"
        public const val PATH: String = "${HubdleConfigReaction.PATH}.$NAME"
    }
}
