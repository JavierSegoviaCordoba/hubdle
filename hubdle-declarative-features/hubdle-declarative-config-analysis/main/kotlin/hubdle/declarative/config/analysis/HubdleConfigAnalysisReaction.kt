package hubdle.declarative.config.analysis

import hubdle.declarative.config.HubdleConfigReaction
import hubdle.declarative.config.analysis.dsl.HubdleConfigAnalysis
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

public class HubdleConfigAnalysisReaction : Reaction<HubdleConfigAnalysis, Project> {

    override fun on(data: HubdleConfigAnalysis, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
        }
    }

    public companion object {
        public const val NAME: String = "analysis"
        public const val PATH: String = "${HubdleConfigReaction.PATH}.$NAME"
    }
}
