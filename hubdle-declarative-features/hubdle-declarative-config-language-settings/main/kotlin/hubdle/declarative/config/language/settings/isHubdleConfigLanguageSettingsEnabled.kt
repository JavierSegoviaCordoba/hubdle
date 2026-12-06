package hubdle.declarative.config.language.settings

import hubdle.declarative.config.isHubdleConfigEnabled
import hubdle.declarative.config.language.settings.dsl.HubdleConfigLanguageSettings
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigLanguageSettings.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigLanguageSettingsReaction.PATH,
        parentEnabled = scope.isHubdleConfigEnabled(project),
    )
