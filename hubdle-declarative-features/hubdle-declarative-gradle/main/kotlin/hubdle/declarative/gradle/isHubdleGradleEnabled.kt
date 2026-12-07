package hubdle.declarative.gradle

import hubdle.declarative.gradle.dsl.HubdleGradle
import hubdle.declarative.gradle.dsl.HubdleGradleVersionCatalogs
import hubdle.declarative.gradle.versioncatalogs.HubdleGradleVersionCatalogsReaction
import hubdle.platform.isFeatureEnabled
import hubdle.platform.isHubdleEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleGradle.isEffectivelyEnabled(project: Project, scope: ReactionScope): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleGradleReaction.PATH,
        parentEnabled = scope.isHubdleEnabled(project),
    )

internal fun ReactionScope.isHubdleGradleEnabled(project: Project): Boolean =
    ancestor(HubdleGradle::class.java)
        .map { feature: HubdleGradle -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)

internal fun HubdleGradleVersionCatalogs.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleGradleVersionCatalogsReaction.PATH,
        parentEnabled = scope.isHubdleGradleEnabled(project),
    )
