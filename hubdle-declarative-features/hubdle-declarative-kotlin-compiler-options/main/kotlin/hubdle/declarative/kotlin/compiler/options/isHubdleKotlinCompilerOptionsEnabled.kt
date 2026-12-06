package hubdle.declarative.kotlin.compiler.options

import hubdle.declarative.kotlin.compiler.options.dsl.HubdleKotlinCompilerOptions
import hubdle.declarative.kotlin.isHubdleKotlinEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleKotlinCompilerOptions.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinCompilerOptionsReaction.PATH,
        parentEnabled = scope.isHubdleKotlinEnabled(project),
    )
