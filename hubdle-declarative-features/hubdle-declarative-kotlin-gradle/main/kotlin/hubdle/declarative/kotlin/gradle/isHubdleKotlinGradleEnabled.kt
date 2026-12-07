package hubdle.declarative.kotlin.gradle

import hubdle.declarative.kotlin.gradle.dsl.HubdleKotlinGradleLibrary
import hubdle.declarative.kotlin.gradle.dsl.HubdleKotlinGradleLibraryFeatures
import hubdle.declarative.kotlin.gradle.dsl.HubdleKotlinGradlePlugin
import hubdle.declarative.kotlin.gradle.dsl.HubdleKotlinGradlePluginFeatures
import hubdle.declarative.kotlin.isHubdleKotlinEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleKotlinGradlePlugin.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinGradlePluginReaction.PATH,
        parentEnabled = scope.isHubdleKotlinEnabled(project),
    )

public fun ReactionScope.isHubdleKotlinGradlePluginEnabled(project: Project): Boolean =
    ancestor(HubdleKotlinGradlePlugin::class.java)
        .map { feature: HubdleKotlinGradlePlugin -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)

internal fun HubdleKotlinGradlePluginFeatures.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinGradlePluginFeaturesReaction.PATH,
        parentEnabled = scope.isHubdleKotlinGradlePluginEnabled(project),
    )

internal fun HubdleKotlinGradleLibrary.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinGradleLibraryReaction.PATH,
        parentEnabled = scope.isHubdleKotlinEnabled(project),
    )

internal fun ReactionScope.isHubdleKotlinGradleLibraryEnabled(project: Project): Boolean =
    ancestor(HubdleKotlinGradleLibrary::class.java)
        .map { feature: HubdleKotlinGradleLibrary -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)

internal fun HubdleKotlinGradleLibraryFeatures.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinGradleLibraryFeaturesReaction.PATH,
        parentEnabled = scope.isHubdleKotlinGradleLibraryEnabled(project),
    )
