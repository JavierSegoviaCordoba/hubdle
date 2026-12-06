package hubdle.declarative.config.explicit.api

import hubdle.declarative.config.explicit.api.dsl.HubdleConfigExplicitApi
import hubdle.declarative.config.isHubdleConfigEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigExplicitApi.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigExplicitApiReaction.PATH,
        parentEnabled = scope.isHubdleConfigEnabled(project),
    )
