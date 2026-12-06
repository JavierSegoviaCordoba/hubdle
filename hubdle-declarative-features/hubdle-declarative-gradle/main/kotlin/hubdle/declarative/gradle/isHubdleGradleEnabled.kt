package hubdle.declarative.gradle

import hubdle.declarative.gradle.dsl.HubdleGradle
import hubdle.declarative.gradle.dsl.HubdleGradlePlugin
import hubdle.declarative.gradle.dsl.HubdleGradleTestKit
import hubdle.declarative.gradle.dsl.HubdleGradleVersionCatalogs
import hubdle.declarative.gradle.plugin.HubdleGradlePluginReaction
import hubdle.declarative.gradle.testkit.HubdleGradleTestKitReaction
import hubdle.declarative.gradle.versioncatalogs.HubdleGradleVersionCatalogsReaction
import hubdle.platform.isFeatureEnabled
import hubdle.platform.isHubdleEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleGradle.isEffectivelyEnabled(project: Project, scope: ReactionScope): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleGradleReaction.PATH,
        parentEnabled = scope.isHubdleEnabled(project),
    )

public fun ReactionScope.isHubdleGradleEnabled(project: Project): Boolean =
    ancestor(HubdleGradle::class.java)
        .map { feature: HubdleGradle -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)

internal fun HubdleGradlePlugin.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleGradlePluginReaction.PATH,
        parentEnabled = scope.isHubdleGradleEnabled(project),
    )

public fun ReactionScope.isHubdleGradlePluginEnabled(project: Project): Boolean =
    ancestor(HubdleGradlePlugin::class.java)
        .map { feature: HubdleGradlePlugin -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)

internal fun HubdleGradleTestKit.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleGradleTestKitReaction.PATH,
        parentEnabled = scope.isHubdleGradleEnabled(project),
    )

internal fun HubdleGradleVersionCatalogs.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleGradleVersionCatalogsReaction.PATH,
        parentEnabled = scope.isHubdleGradleEnabled(project),
    )
