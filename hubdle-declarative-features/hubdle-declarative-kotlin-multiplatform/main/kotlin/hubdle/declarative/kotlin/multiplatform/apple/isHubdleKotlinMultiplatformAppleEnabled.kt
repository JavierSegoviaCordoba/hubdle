package hubdle.declarative.kotlin.multiplatform.apple

import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformApple
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformIos
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformMacos
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformTvos
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformWatchos
import hubdle.declarative.kotlin.multiplatform.isHubdleKotlinMultiplatformEnabled
import hubdle.platform.dsl.HubdleFeature
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleKotlinMultiplatformApple.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinMultiplatformAppleReaction.PATH,
        parentEnabled = scope.isHubdleKotlinMultiplatformEnabled(project),
    )

private fun ReactionScope.isHubdleKotlinMultiplatformAppleEnabled(project: Project): Boolean =
    ancestor(HubdleKotlinMultiplatformApple::class.java)
        .map { feature: HubdleKotlinMultiplatformApple ->
            feature.isEffectivelyEnabled(project, this)
        }
        .orElse(false)

private fun HubdleFeature.isNativeGroupEnabled(
    project: Project,
    scope: ReactionScope,
    path: String,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = path,
        parentEnabled = scope.isHubdleKotlinMultiplatformAppleEnabled(project),
    )

internal fun HubdleKotlinMultiplatformIos.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean = isNativeGroupEnabled(project, scope, HubdleKotlinMultiplatformIosReaction.PATH)

internal fun HubdleKotlinMultiplatformMacos.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean = isNativeGroupEnabled(project, scope, HubdleKotlinMultiplatformMacosReaction.PATH)

internal fun HubdleKotlinMultiplatformTvos.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean = isNativeGroupEnabled(project, scope, HubdleKotlinMultiplatformTvosReaction.PATH)

internal fun HubdleKotlinMultiplatformWatchos.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean = isNativeGroupEnabled(project, scope, HubdleKotlinMultiplatformWatchosReaction.PATH)
