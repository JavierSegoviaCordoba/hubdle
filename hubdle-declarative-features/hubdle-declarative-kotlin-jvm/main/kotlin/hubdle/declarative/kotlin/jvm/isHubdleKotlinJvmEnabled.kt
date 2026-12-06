package hubdle.declarative.kotlin.jvm

import hubdle.declarative.kotlin.isHubdleKotlinEnabled
import hubdle.declarative.kotlin.jvm.dsl.HubdleJvmToolchain
import hubdle.declarative.kotlin.jvm.dsl.HubdleKotlinJvm
import hubdle.declarative.kotlin.jvm.dsl.HubdleKotlinJvmFeatures
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleKotlinJvm.isEffectivelyEnabled(project: Project, scope: ReactionScope): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinJvmReaction.PATH,
        parentEnabled = scope.isHubdleKotlinEnabled(project),
    )

internal fun ReactionScope.isHubdleKotlinJvmEnabled(project: Project): Boolean =
    ancestor(HubdleKotlinJvm::class.java)
        .map { feature: HubdleKotlinJvm -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)

internal fun HubdleKotlinJvmFeatures.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinJvmFeaturesReaction.PATH,
        parentEnabled = scope.isHubdleKotlinJvmEnabled(project),
    )

internal fun HubdleJvmToolchain.isEffectivelyEnabled(project: Project): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinJvmFeaturesReaction.JVM_TOOLCHAIN_PATH,
        parentEnabled = true,
    )

internal fun ReactionScope.isHubdleKotlinJvmFeaturesEnabled(project: Project): Boolean =
    ancestor(HubdleKotlinJvmFeatures::class.java)
        .map { feature: HubdleKotlinJvmFeatures -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)
