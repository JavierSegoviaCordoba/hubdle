package hubdle.declarative.config.documentation.readme

import hubdle.declarative.config.documentation.HubdleConfigDocumentationReaction
import hubdle.declarative.config.documentation.readme.dsl.HubdleConfigDocumentationReadme
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

public class HubdleConfigDocumentationReadmeReaction :
    Reaction<HubdleConfigDocumentationReadme, Project> {

    override fun on(data: HubdleConfigDocumentationReadme, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
        }
    }

    public companion object {
        public const val NAME: String = "readme"
        public const val PATH: String = "${HubdleConfigDocumentationReaction.PATH}.$NAME"
    }
}
