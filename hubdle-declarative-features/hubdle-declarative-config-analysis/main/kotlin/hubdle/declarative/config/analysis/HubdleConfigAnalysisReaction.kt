package hubdle.declarative.config.analysis

import hubdle.declarative.config.analysis.dsl.HubdleConfigAnalysis
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleConfigAnalysisReaction : Reaction<HubdleConfigAnalysis, Project> {

    override fun on(data: HubdleConfigAnalysis, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
        }
    }

    companion object {
        const val NAME: String = "analysis"
        const val PATH: String = "hubdle.config.analysis"
    }
}
