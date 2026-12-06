package hubdle.declarative.config.install

import hubdle.declarative.config.install.dsl.HubdleConfigInstall
import hubdle.declarative.config.isHubdleConfigEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigInstall.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigInstallReaction.PATH,
        parentEnabled = scope.isHubdleConfigEnabled(project),
    )

internal fun ReactionScope.isHubdleConfigInstallEnabled(project: Project): Boolean =
    ancestor(HubdleConfigInstall::class.java)
        .map { feature: HubdleConfigInstall -> feature.isEffectivelyEnabled(project, this) }
        .orElse(false)
