package hubdle.declarative.config.documentation.api

import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentationApi
import hubdle.declarative.config.documentation.isHubdleConfigDocumentationEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigDocumentationApi.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigDocumentationApiReaction.PATH,
        parentEnabled = scope.isHubdleConfigDocumentationEnabled(project),
    )
