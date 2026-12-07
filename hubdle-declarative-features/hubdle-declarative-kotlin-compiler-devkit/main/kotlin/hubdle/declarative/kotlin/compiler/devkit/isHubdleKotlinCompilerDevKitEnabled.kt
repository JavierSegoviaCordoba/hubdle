package hubdle.declarative.kotlin.compiler.devkit

import hubdle.declarative.kotlin.compiler.devkit.dsl.HubdleKotlinCompilerLibrary
import hubdle.declarative.kotlin.compiler.devkit.dsl.HubdleKotlinCompilerPlugin
import hubdle.declarative.kotlin.isHubdleKotlinEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleKotlinCompilerLibrary.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinCompilerLibraryReaction.PATH,
        parentEnabled = scope.isHubdleKotlinEnabled(project),
    )

internal fun HubdleKotlinCompilerPlugin.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinCompilerPluginReaction.PATH,
        parentEnabled = scope.isHubdleKotlinEnabled(project),
    )
