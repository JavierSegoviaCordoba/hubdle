package hubdle.declarative.config.documentation.site.analysis

import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentationSiteAnalysis
import hubdle.declarative.config.documentation.site.isHubdleConfigDocumentationSiteEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigDocumentationSiteAnalysis.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigDocumentationSiteAnalysisReaction.PATH,
        parentEnabled = scope.isHubdleConfigDocumentationSiteEnabled(project),
    )
