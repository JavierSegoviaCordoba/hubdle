package hubdle.declarative.config.documentation.site.analysis

import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentationSiteAnalysis
import hubdle.declarative.config.documentation.site.PreBuildSiteTask
import hubdle.platform.HubdleProperties
import hubdle.platform.findPropertyOrEnvironmentVariable
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleConfigDocumentationSiteAnalysisReaction :
    Reaction<HubdleConfigDocumentationSiteAnalysis, Project> {

    override fun on(
        data: HubdleConfigDocumentationSiteAnalysis,
        project: Project,
        scope: ReactionScope,
    ) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureSiteAnalysis(data)
        } else {
            project.disableSiteAnalysis()
        }
    }

    private fun Project.configureSiteAnalysis(data: HubdleConfigDocumentationSiteAnalysis) {
        val qodanaProjectKey: String? =
            data.qodanaProjectKey().orNull ?: findPropertyOrEnvironmentVariable(QODANA, QODANA)
        tasks.withType(PreBuildSiteTask::class.java).configureEach { task: PreBuildSiteTask ->
            task.qodana.set(data.qodana())
            task.sonar.set(data.sonar())
            if (qodanaProjectKey != null) task.qodanaProjectKey.set(qodanaProjectKey)
        }
    }

    private fun Project.disableSiteAnalysis() {
        tasks.withType(PreBuildSiteTask::class.java).configureEach { task: PreBuildSiteTask ->
            task.qodana.set(false)
            task.sonar.set(false)
        }
    }

    companion object {
        const val NAME: String = "analysis"
        const val PATH: String = "hubdle.config.documentation.site.analysis"
        private const val QODANA: String = HubdleProperties.Analysis.Qodana.ProjectKey
    }
}
