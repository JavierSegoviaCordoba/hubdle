package hubdle.declarative.kotlin.features.extended.stdlib

import hubdle.declarative.kotlin.features.dsl.HubdleKotlinFeaturesExtendedStdlib
import hubdle.declarative.kotlin.features.isHubdleKotlinFeaturesEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleKotlinFeaturesExtendedStdlib.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinFeaturesExtendedStdlibReaction.PATH,
        parentEnabled = scope.isHubdleKotlinFeaturesEnabled(project),
    )
