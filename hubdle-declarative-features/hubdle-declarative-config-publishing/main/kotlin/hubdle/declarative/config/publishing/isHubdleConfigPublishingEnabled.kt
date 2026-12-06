package hubdle.declarative.config.publishing

import hubdle.declarative.config.isHubdleConfigEnabled
import hubdle.declarative.config.publishing.dsl.HubdleConfigPublishing
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigPublishing.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigPublishingReaction.PATH,
        parentEnabled = scope.isHubdleConfigEnabled(project),
    )

internal fun ReactionScope.isHubdleConfigPublishingEnabled(project: Project): Boolean =
    ancestor(HubdleConfigPublishing::class.java)
        .map { feature: HubdleConfigPublishing -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)
