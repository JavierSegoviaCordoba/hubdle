package hubdle.declarative.config.testing

import hubdle.declarative.config.isHubdleConfigEnabled
import hubdle.declarative.config.testing.dsl.HubdleConfigTesting
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigTesting.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigTestingReaction.PATH,
        parentEnabled = scope.isHubdleConfigEnabled(project),
    )
