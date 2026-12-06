package hubdle.declarative.kotlin.features.buildkonfig

import hubdle.declarative.kotlin.features.dsl.HubdleKotlinFeaturesBuildKonfig
import hubdle.declarative.kotlin.features.isHubdleKotlinFeaturesEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleKotlinFeaturesBuildKonfig.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinFeaturesBuildKonfigReaction.PATH,
        parentEnabled = scope.isHubdleKotlinFeaturesEnabled(project),
    )
