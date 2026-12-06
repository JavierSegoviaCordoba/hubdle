package hubdle.declarative.config.coverage

import hubdle.declarative.config.coverage.dsl.HubdleConfigCoverage
import hubdle.declarative.config.isHubdleConfigEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigCoverage.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigCoverageReaction.PATH,
        parentEnabled = scope.isHubdleConfigEnabled(project),
    )
