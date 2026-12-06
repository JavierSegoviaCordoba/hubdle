package hubdle.declarative.kotlin.jvm.intellij

import hubdle.declarative.kotlin.jvm.dsl.HubdleKotlinJvmFeaturesIntellij
import hubdle.declarative.kotlin.jvm.dsl.HubdleKotlinJvmFeaturesIntellijPlugin
import hubdle.declarative.kotlin.jvm.isHubdleKotlinJvmFeaturesEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleKotlinJvmFeaturesIntellij.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinJvmFeaturesIntellijReaction.PATH,
        parentEnabled = scope.isHubdleKotlinJvmFeaturesEnabled(project),
    )

internal fun ReactionScope.isHubdleKotlinJvmFeaturesIntellijEnabled(project: Project): Boolean =
    ancestor(HubdleKotlinJvmFeaturesIntellij::class.java)
        .map { feature: HubdleKotlinJvmFeaturesIntellij ->
            feature.isEffectivelyEnabled(project, this)
        }
        .orElse(false)

internal fun HubdleKotlinJvmFeaturesIntellijPlugin.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinJvmFeaturesIntellijPluginReaction.PATH,
        parentEnabled = scope.isHubdleKotlinJvmFeaturesIntellijEnabled(project),
    )
