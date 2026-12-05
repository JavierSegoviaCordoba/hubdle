package hubdle.declarative.config

import hubdle.declarative.config.dsl.HubdleConfig
import hubdle.platform.isFeatureEnabled
import hubdle.platform.isHubdleEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfig.isEffectivelyEnabled(project: Project, scope: ReactionScope): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigReaction.PATH,
        parentEnabled = scope.isHubdleEnabled(project),
    )

public fun ReactionScope.isHubdleConfigEnabled(project: Project): Boolean =
    ancestor(HubdleConfig::class.java)
        .map { feature: HubdleConfig -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)
