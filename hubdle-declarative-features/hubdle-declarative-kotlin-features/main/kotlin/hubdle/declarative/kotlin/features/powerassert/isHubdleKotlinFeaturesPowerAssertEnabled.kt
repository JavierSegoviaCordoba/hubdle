package hubdle.declarative.kotlin.features.powerassert

import hubdle.declarative.kotlin.features.dsl.HubdleKotlinFeaturesPowerAssert
import hubdle.declarative.kotlin.features.isHubdleKotlinFeaturesEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleKotlinFeaturesPowerAssert.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinFeaturesPowerAssertReaction.PATH,
        parentEnabled = scope.isHubdleKotlinFeaturesEnabled(project),
    )
