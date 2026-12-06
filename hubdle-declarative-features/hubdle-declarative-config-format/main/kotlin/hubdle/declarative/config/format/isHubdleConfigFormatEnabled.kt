package hubdle.declarative.config.format

import hubdle.declarative.config.format.dsl.HubdleConfigFormat
import hubdle.declarative.config.isHubdleConfigEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigFormat.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigFormatReaction.PATH,
        parentEnabled = scope.isHubdleConfigEnabled(project),
    )
