package hubdle.declarative.kotlin

import hubdle.declarative.kotlin.dsl.HubdleKotlin
import hubdle.platform.isFeatureEnabled
import hubdle.platform.isHubdleEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleKotlin.isEffectivelyEnabled(project: Project, scope: ReactionScope): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinReaction.PATH,
        parentEnabled = scope.isHubdleEnabled(project),
    )

public fun ReactionScope.isHubdleKotlinEnabled(project: Project): Boolean =
    ancestor(HubdleKotlin::class.java)
        .map { feature: HubdleKotlin -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)
