package hubdle.declarative.java

import hubdle.declarative.java.dsl.HubdleJava
import hubdle.declarative.java.dsl.HubdleJavaFeatures
import hubdle.platform.dsl.HubdleJvmToolchain
import hubdle.platform.isFeatureEnabled
import hubdle.platform.isHubdleEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleJava.isEffectivelyEnabled(project: Project, scope: ReactionScope): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleJavaReaction.PATH,
        parentEnabled = scope.isHubdleEnabled(project),
    )

internal fun ReactionScope.isHubdleJavaEnabled(project: Project): Boolean =
    ancestor(HubdleJava::class.java)
        .map { feature: HubdleJava -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)

internal fun HubdleJavaFeatures.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleJavaFeaturesReaction.PATH,
        parentEnabled = scope.isHubdleJavaEnabled(project),
    )

internal fun HubdleJvmToolchain.isEffectivelyEnabled(project: Project): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleJavaFeaturesReaction.JVM_TOOLCHAIN_PATH,
        parentEnabled = true,
    )

internal fun ReactionScope.isHubdleJavaFeaturesEnabled(project: Project): Boolean =
    ancestor(HubdleJavaFeatures::class.java)
        .map { feature: HubdleJavaFeatures -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)
