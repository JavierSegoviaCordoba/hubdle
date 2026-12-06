package hubdle.declarative.kotlin.features.molecule

import hubdle.declarative.kotlin.features.dsl.HubdleKotlinFeaturesMolecule
import hubdle.declarative.kotlin.features.isHubdleKotlinFeaturesEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleKotlinFeaturesMolecule.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinFeaturesMoleculeReaction.PATH,
        parentEnabled = scope.isHubdleKotlinFeaturesEnabled(project),
    )
