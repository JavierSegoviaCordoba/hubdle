package hubdle.declarative.settings.buildscan

import com.gradle.develocity.agent.gradle.DevelocityConfiguration
import com.gradle.develocity.agent.gradle.scan.BuildScanConfiguration
import com.gradle.develocity.agent.gradle.scan.BuildScanPublishingConfiguration.PublishingContext
import hubdle.declarative.settings.dsl.HubdleSettingsBuildScan
import hubdle.declarative.settings.isHubdleSettingsEnabled
import hubdle.platform.isEnabled
import hubdle.platform.isFeatureEnabled
import hubdle.platform.logLifecycle
import org.gradle.api.initialization.Settings
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleSettingsBuildScanReaction : Reaction<HubdleSettingsBuildScan, Settings> {

    override fun on(data: HubdleSettingsBuildScan, settings: Settings, scope: ReactionScope) {
        val isEnabled: Boolean =
            settings.isFeatureEnabled(
                feature = data,
                path = PATH,
                parentEnabled = scope.isHubdleSettingsEnabled(settings),
            )
        if (isEnabled) {
            settings.logLifecycle(data, NAME) { "Feature '$NAME' enabled" }
            val publishAlways: Boolean = settings.isEnabled(data.publishAlways().get())
            settings.logLifecycle(data, NAME) { "Build scans are published always: $publishAlways" }
            settings.pluginManager.apply(DEVELOCITY_PLUGIN_ID)
            settings.extensions.configure(DevelocityConfiguration::class.java) {
                develocity: DevelocityConfiguration ->
                develocity.buildScan { scan: BuildScanConfiguration ->
                    scan.publishing.onlyIf { _: PublishingContext -> publishAlways }
                    scan.termsOfUseUrl.set(TERMS_OF_USE_URL)
                    scan.termsOfUseAgree.set(TERMS_OF_USE_AGREE)
                }
            }
        }
    }

    companion object {
        const val NAME: String = "buildScan"
        const val PATH: String = "hubdle.settings.buildScan"
        private const val DEVELOCITY_PLUGIN_ID: String = "com.gradle.develocity"
        private const val TERMS_OF_USE_URL: String = "https://gradle.com/terms-of-service"
        private const val TERMS_OF_USE_AGREE: String = "yes"
    }
}
