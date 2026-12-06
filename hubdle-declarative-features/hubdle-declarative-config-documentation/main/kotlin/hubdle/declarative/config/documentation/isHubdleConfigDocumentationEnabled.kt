package hubdle.declarative.config.documentation

import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentation
import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentationApi
import hubdle.declarative.config.isHubdleConfigEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigDocumentation.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigDocumentationReaction.PATH,
        parentEnabled = scope.isHubdleConfigEnabled(project),
    )

internal fun ReactionScope.isHubdleConfigDocumentationEnabled(project: Project): Boolean =
    ancestor(HubdleConfigDocumentation::class.java)
        .map { feature: HubdleConfigDocumentation -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)

internal fun HubdleConfigDocumentationApi.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigDocumentationApiReaction.PATH,
        parentEnabled = scope.isHubdleConfigDocumentationEnabled(project),
    )
