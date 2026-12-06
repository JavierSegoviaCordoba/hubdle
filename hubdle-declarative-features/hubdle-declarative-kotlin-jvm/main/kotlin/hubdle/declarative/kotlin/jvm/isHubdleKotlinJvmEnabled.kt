package hubdle.declarative.kotlin.jvm

import hubdle.declarative.kotlin.isHubdleKotlinEnabled
import hubdle.declarative.kotlin.jvm.dsl.HubdleKotlinJvm
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleKotlinJvm.isEffectivelyEnabled(project: Project, scope: ReactionScope): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleKotlinJvmReaction.PATH,
        parentEnabled = scope.isHubdleKotlinEnabled(project),
    )
