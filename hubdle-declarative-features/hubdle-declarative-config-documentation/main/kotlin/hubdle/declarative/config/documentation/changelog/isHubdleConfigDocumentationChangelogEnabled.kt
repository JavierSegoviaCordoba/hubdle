package hubdle.declarative.config.documentation.changelog

import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentationChangelog
import hubdle.declarative.config.documentation.isHubdleConfigDocumentationEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigDocumentationChangelog.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigDocumentationChangelogReaction.PATH,
        parentEnabled = scope.isHubdleConfigDocumentationEnabled(project),
    )
