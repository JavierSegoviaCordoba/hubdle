package hubdle.declarative.config.documentation.readme.badges

import hubdle.declarative.config.documentation.readme.badges.dsl.HubdleConfigDocumentationReadmeBadges
import hubdle.declarative.config.documentation.readme.isHubdleConfigDocumentationReadmeEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigDocumentationReadmeBadges.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigDocumentationReadmeBadgesReaction.PATH,
        parentEnabled = scope.isHubdleConfigDocumentationReadmeEnabled(project),
    )
