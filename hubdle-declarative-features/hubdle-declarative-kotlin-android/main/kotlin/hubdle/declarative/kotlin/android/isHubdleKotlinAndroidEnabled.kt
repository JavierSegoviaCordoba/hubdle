package hubdle.declarative.kotlin.android

import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroid
import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroidApplication
import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroidBuildFeatures
import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroidFeatures
import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroidLibrary
import hubdle.declarative.kotlin.isHubdleKotlinEnabled
import hubdle.platform.dsl.HubdleJvmToolchain
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleKotlinAndroid.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinAndroidReaction.PATH,
        parentEnabled = scope.isHubdleKotlinEnabled(project),
    )

internal fun ReactionScope.isHubdleKotlinAndroidEnabled(project: Project): Boolean =
    ancestor(HubdleKotlinAndroid::class.java)
        .map { feature: HubdleKotlinAndroid -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)

internal fun HubdleKotlinAndroidApplication.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinAndroidApplicationReaction.PATH,
        parentEnabled = scope.isHubdleKotlinAndroidEnabled(project),
    )

internal fun HubdleKotlinAndroidLibrary.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinAndroidLibraryReaction.PATH,
        parentEnabled = scope.isHubdleKotlinAndroidEnabled(project),
    )

internal fun HubdleKotlinAndroidFeatures.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinAndroidFeaturesReaction.PATH,
        parentEnabled = scope.isHubdleKotlinAndroidEnabled(project),
    )

internal fun HubdleJvmToolchain.isEffectivelyEnabled(project: Project): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinAndroidFeaturesReaction.JVM_TOOLCHAIN_PATH,
        parentEnabled = true,
    )

internal fun ReactionScope.isHubdleKotlinAndroidFeaturesEnabled(project: Project): Boolean =
    ancestor(HubdleKotlinAndroidFeatures::class.java)
        .map { feature: HubdleKotlinAndroidFeatures -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)

internal fun HubdleKotlinAndroidBuildFeatures.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinAndroidBuildFeaturesReaction.PATH,
        parentEnabled = scope.isHubdleKotlinAndroidFeaturesEnabled(project),
    )
