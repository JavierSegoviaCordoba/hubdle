package hubdle.declarative.config.publishing.maven

import hubdle.declarative.config.publishing.dsl.HubdleConfigPublishingMaven
import hubdle.declarative.config.publishing.isHubdleConfigPublishingEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigPublishingMaven.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigPublishingMavenReaction.PATH,
        parentEnabled = scope.isHubdleConfigPublishingEnabled(project),
    )

internal fun ReactionScope.isHubdleConfigPublishingMavenEnabled(project: Project): Boolean =
    ancestor(HubdleConfigPublishingMaven::class.java)
        .map { feature: HubdleConfigPublishingMaven -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)
