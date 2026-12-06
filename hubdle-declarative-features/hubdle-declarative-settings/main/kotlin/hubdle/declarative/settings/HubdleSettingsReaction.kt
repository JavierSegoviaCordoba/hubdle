package hubdle.declarative.settings

import hubdle.declarative.settings.dsl.HubdleSettings
import hubdle.platform.isFeatureEnabled
import hubdle.platform.logLifecycle
import org.gradle.api.initialization.Settings
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleSettingsReaction : Reaction<HubdleSettings, Settings> {

    override fun on(data: HubdleSettings, settings: Settings, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(settings)) {
            settings.logLifecycle(data, NAME) { "Feature '$NAME' enabled" }
        }
    }

    companion object {
        const val NAME: String = "settings"
        const val PATH: String = "hubdle.settings"
    }
}

internal fun HubdleSettings.isEffectivelyEnabled(settings: Settings): Boolean =
    settings.isFeatureEnabled(
        feature = this,
        path = HubdleSettingsReaction.PATH,
        parentEnabled = true,
    )

internal fun ReactionScope.isHubdleSettingsEnabled(settings: Settings): Boolean =
    ancestor(HubdleSettings::class.java)
        .map { feature: HubdleSettings -> feature.isEffectivelyEnabled(settings) }
        .orElse(false)
