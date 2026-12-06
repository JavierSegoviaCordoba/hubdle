package hubdle.declarative.config.versioning

import hubdle.declarative.config.isHubdleConfigEnabled
import hubdle.declarative.config.versioning.dsl.HubdleConfigVersioning
import hubdle.declarative.config.versioning.dsl.HubdleConfigVersioningSemver
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigVersioning.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigVersioningReaction.PATH,
        parentEnabled = scope.isHubdleConfigEnabled(project),
    )

internal fun HubdleConfigVersioningSemver.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigVersioningSemverReaction.PATH,
        parentEnabled = scope.isHubdleConfigVersioningEnabled(project),
    )

internal fun ReactionScope.isHubdleConfigVersioningEnabled(project: Project): Boolean =
    ancestor(HubdleConfigVersioning::class.java)
        .map { feature: HubdleConfigVersioning -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)
