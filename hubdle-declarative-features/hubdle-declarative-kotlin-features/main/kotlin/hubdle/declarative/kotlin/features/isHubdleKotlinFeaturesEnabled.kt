package hubdle.declarative.kotlin.features

import hubdle.declarative.kotlin.features.dsl.HubdleKotlinFeatures
import hubdle.declarative.kotlin.isHubdleKotlinEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleKotlinFeatures.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinFeaturesReaction.PATH,
        parentEnabled = scope.isHubdleKotlinEnabled(project),
    )

internal fun ReactionScope.isHubdleKotlinFeaturesEnabled(project: Project): Boolean =
    ancestor(HubdleKotlinFeatures::class.java)
        .map { feature: HubdleKotlinFeatures -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)
