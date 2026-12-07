package hubdle.declarative.kotlin.android

import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroid
import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroidApplication
import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroidLibrary
import hubdle.declarative.kotlin.isHubdleKotlinEnabled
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
