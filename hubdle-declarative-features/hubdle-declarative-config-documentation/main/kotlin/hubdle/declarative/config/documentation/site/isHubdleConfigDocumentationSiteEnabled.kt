package hubdle.declarative.config.documentation.site

import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentationSite
import hubdle.declarative.config.documentation.isHubdleConfigDocumentationEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigDocumentationSite.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigDocumentationSiteReaction.PATH,
        parentEnabled = scope.isHubdleConfigDocumentationEnabled(project),
    )

internal fun ReactionScope.isHubdleConfigDocumentationSiteEnabled(project: Project): Boolean =
    ancestor(HubdleConfigDocumentationSite::class.java)
        .map { feature: HubdleConfigDocumentationSite ->
            feature.isEffectivelyEnabled(project, this)
        }
        .orElse(false)
