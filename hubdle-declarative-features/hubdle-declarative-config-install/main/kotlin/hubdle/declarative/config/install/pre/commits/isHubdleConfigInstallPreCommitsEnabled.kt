package hubdle.declarative.config.install.pre.commits

import hubdle.declarative.config.install.dsl.HubdleConfigInstallPreCommits
import hubdle.declarative.config.install.isHubdleConfigInstallEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigInstallPreCommits.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigInstallPreCommitsReaction.PATH,
        parentEnabled = scope.isHubdleConfigInstallEnabled(project),
    )
