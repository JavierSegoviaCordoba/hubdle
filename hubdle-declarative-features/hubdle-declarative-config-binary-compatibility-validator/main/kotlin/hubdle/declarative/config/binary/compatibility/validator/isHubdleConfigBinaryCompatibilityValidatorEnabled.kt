package hubdle.declarative.config.binary.compatibility.validator

import hubdle.declarative.config.binary.compatibility.validator.dsl.HubdleConfigBinaryCompatibilityValidator
import hubdle.declarative.config.isHubdleConfigEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigBinaryCompatibilityValidator.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigBinaryCompatibilityValidatorReaction.PATH,
        parentEnabled = scope.isHubdleConfigEnabled(project),
    )
