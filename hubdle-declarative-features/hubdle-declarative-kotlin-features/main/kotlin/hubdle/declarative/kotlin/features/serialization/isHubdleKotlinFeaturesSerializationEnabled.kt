package hubdle.declarative.kotlin.features.serialization

import hubdle.declarative.kotlin.features.dsl.HubdleKotlinFeaturesSerialization
import hubdle.declarative.kotlin.features.isHubdleKotlinFeaturesEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleKotlinFeaturesSerialization.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinFeaturesSerializationReaction.PATH,
        parentEnabled = scope.isHubdleKotlinFeaturesEnabled(project),
    )
