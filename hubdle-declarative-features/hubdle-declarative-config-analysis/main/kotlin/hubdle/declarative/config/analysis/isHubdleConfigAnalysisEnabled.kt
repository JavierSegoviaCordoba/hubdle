package hubdle.declarative.config.analysis

import hubdle.declarative.config.analysis.dsl.HubdleConfigAnalysis
import hubdle.declarative.config.analysis.dsl.HubdleConfigAnalysisDetekt
import hubdle.declarative.config.analysis.dsl.HubdleConfigAnalysisReports
import hubdle.declarative.config.analysis.dsl.HubdleConfigAnalysisSonar
import hubdle.declarative.config.isHubdleConfigEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigAnalysis.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigAnalysisReaction.PATH,
        parentEnabled = scope.isHubdleConfigEnabled(project),
    )

internal fun HubdleConfigAnalysisDetekt.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigAnalysisDetektReaction.PATH,
        parentEnabled = scope.isHubdleConfigAnalysisEnabled(project),
    )

internal fun HubdleConfigAnalysisReports.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigAnalysisReportsReaction.PATH,
        parentEnabled = scope.isHubdleConfigAnalysisDetektEnabled(project),
    )

internal fun ReactionScope.isHubdleConfigAnalysisDetektEnabled(project: Project): Boolean =
    ancestor(HubdleConfigAnalysisDetekt::class.java)
        .map { feature: HubdleConfigAnalysisDetekt -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)

internal fun ReactionScope.isHubdleConfigAnalysisEnabled(project: Project): Boolean =
    ancestor(HubdleConfigAnalysis::class.java)
        .map { feature: HubdleConfigAnalysis -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)

internal fun HubdleConfigAnalysisSonar.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigAnalysisSonarReaction.PATH,
        parentEnabled = scope.isHubdleConfigAnalysisEnabled(project),
    )
