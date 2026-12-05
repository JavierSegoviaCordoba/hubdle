package hubdle.declarative.config.analysis.sonar

import hubdle.declarative.config.analysis.isHubdleConfigAnalysisEnabled
import hubdle.declarative.config.analysis.sonar.dsl.HubdleConfigAnalysisSonar
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

public fun HubdleConfigAnalysisSonar.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigAnalysisSonarReaction.PATH,
        parentEnabled = scope.isHubdleConfigAnalysisEnabled(project),
    )

public fun ReactionScope.isHubdleConfigAnalysisSonarEnabled(project: Project): Boolean =
    ancestor(HubdleConfigAnalysisSonar::class.java)
        .map { feature: HubdleConfigAnalysisSonar -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)
