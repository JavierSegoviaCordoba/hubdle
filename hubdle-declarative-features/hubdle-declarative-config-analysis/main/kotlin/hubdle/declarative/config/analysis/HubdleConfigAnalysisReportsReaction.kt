package hubdle.declarative.config.analysis

import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektReports
import hubdle.declarative.config.analysis.dsl.HubdleConfigAnalysisReports
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleConfigAnalysisReportsReaction :
    Reaction<HubdleConfigAnalysisReports, Project> {

    override fun on(data: HubdleConfigAnalysisReports, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureReports(data)
        }
    }

    private fun Project.configureReports(data: HubdleConfigAnalysisReports) {
        tasks.withType(Detekt::class.java).configureEach { detekt: Detekt ->
            detekt.reports { reports: DetektReports ->
                reports.markdown.required.set(data.md())
                reports.html.required.set(data.html())
                reports.sarif.required.set(data.sarif())
                reports.checkstyle.required.set(data.xml())
            }
        }
    }

    companion object {
        const val NAME: String = "reports"
        const val PATH: String = "hubdle.config.analysis.detekt.reports"
    }
}
