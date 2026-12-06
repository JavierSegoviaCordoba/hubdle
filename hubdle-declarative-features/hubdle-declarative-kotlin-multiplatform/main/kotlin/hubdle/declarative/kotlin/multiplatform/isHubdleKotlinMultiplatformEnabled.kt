package hubdle.declarative.kotlin.multiplatform

import hubdle.declarative.kotlin.isHubdleKotlinEnabled
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatform
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformAndroid
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformCommon
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformJs
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformJvm
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformJvmAndAndroid
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformLinux
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformMingw
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformNative
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformWasm
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformWasmJs
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformWasmWasi
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleKotlinMultiplatform.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinMultiplatformReaction.PATH,
        parentEnabled = scope.isHubdleKotlinEnabled(project),
    )

internal fun ReactionScope.isHubdleKotlinMultiplatformEnabled(project: Project): Boolean =
    ancestor(HubdleKotlinMultiplatform::class.java)
        .map { feature: HubdleKotlinMultiplatform -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)

internal fun HubdleKotlinMultiplatformCommon.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinMultiplatformCommonReaction.PATH,
        parentEnabled = scope.isHubdleKotlinMultiplatformEnabled(project),
    )

internal fun HubdleKotlinMultiplatformJvm.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinMultiplatformJvmReaction.PATH,
        parentEnabled = scope.isHubdleKotlinMultiplatformEnabled(project),
    )

internal fun HubdleKotlinMultiplatformJs.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinMultiplatformJsReaction.PATH,
        parentEnabled = scope.isHubdleKotlinMultiplatformEnabled(project),
    )

internal fun HubdleKotlinMultiplatformWasm.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinMultiplatformWasmReaction.PATH,
        parentEnabled = scope.isHubdleKotlinMultiplatformEnabled(project),
    )

internal fun ReactionScope.isHubdleKotlinMultiplatformWasmEnabled(project: Project): Boolean =
    ancestor(HubdleKotlinMultiplatformWasm::class.java)
        .map { feature: HubdleKotlinMultiplatformWasm ->
            feature.isEffectivelyEnabled(project, this)
        }
        .orElse(false)

internal fun HubdleKotlinMultiplatformWasmJs.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinMultiplatformWasmJsReaction.PATH,
        parentEnabled = scope.isHubdleKotlinMultiplatformWasmEnabled(project),
    )

internal fun HubdleKotlinMultiplatformWasmWasi.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinMultiplatformWasmWasiReaction.PATH,
        parentEnabled = scope.isHubdleKotlinMultiplatformWasmEnabled(project),
    )

internal fun HubdleKotlinMultiplatformLinux.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinMultiplatformLinuxReaction.PATH,
        parentEnabled = scope.isHubdleKotlinMultiplatformEnabled(project),
    )

internal fun HubdleKotlinMultiplatformMingw.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinMultiplatformMingwReaction.PATH,
        parentEnabled = scope.isHubdleKotlinMultiplatformEnabled(project),
    )

internal fun HubdleKotlinMultiplatformNative.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinMultiplatformNativeReaction.PATH,
        parentEnabled = scope.isHubdleKotlinMultiplatformEnabled(project),
    )

internal fun HubdleKotlinMultiplatformAndroid.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinMultiplatformAndroidReaction.PATH,
        parentEnabled = scope.isHubdleKotlinMultiplatformEnabled(project),
    )

internal fun HubdleKotlinMultiplatformJvmAndAndroid.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinMultiplatformJvmAndAndroidReaction.PATH,
        parentEnabled = scope.isHubdleKotlinMultiplatformEnabled(project),
    )
