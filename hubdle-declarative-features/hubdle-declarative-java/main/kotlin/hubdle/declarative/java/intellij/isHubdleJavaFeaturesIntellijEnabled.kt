package hubdle.declarative.java.intellij

import hubdle.declarative.java.dsl.HubdleJavaFeaturesIntellij
import hubdle.declarative.java.dsl.HubdleJavaFeaturesIntellijPlugin
import hubdle.declarative.java.isHubdleJavaFeaturesEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleJavaFeaturesIntellij.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleJavaFeaturesIntellijReaction.PATH,
        parentEnabled = scope.isHubdleJavaFeaturesEnabled(project),
    )

internal fun ReactionScope.isHubdleJavaFeaturesIntellijEnabled(project: Project): Boolean =
    ancestor(HubdleJavaFeaturesIntellij::class.java)
        .map { feature: HubdleJavaFeaturesIntellij ->
            feature.isEffectivelyEnabled(project, this)
        }
        .orElse(false)

internal fun HubdleJavaFeaturesIntellijPlugin.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleJavaFeaturesIntellijPluginReaction.PATH,
        parentEnabled = scope.isHubdleJavaFeaturesIntellijEnabled(project),
    )
