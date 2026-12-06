package hubdle.declarative.kotlin.jvm.application

import hubdle.declarative.kotlin.jvm.dsl.HubdleKotlinJvmFeaturesApplication
import hubdle.declarative.kotlin.jvm.isHubdleKotlinJvmFeaturesEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleKotlinJvmFeaturesApplication.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinJvmFeaturesApplicationReaction.PATH,
        parentEnabled = scope.isHubdleKotlinJvmFeaturesEnabled(project),
    )
