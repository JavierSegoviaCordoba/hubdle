package hubdle.declarative.settings.autoinclude

import hubdle.declarative.settings.dsl.HubdleSettingsAutoInclude
import hubdle.declarative.settings.isHubdleSettingsEnabled
import hubdle.platform.isFeatureEnabled
import hubdle.platform.logLifecycle
import java.io.File
import org.gradle.api.initialization.Settings
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleSettingsAutoIncludeReaction : Reaction<HubdleSettingsAutoInclude, Settings> {

    override fun on(data: HubdleSettingsAutoInclude, settings: Settings, scope: ReactionScope) {
        val isEnabled: Boolean =
            settings.isFeatureEnabled(
                feature = data,
                path = PATH,
                parentEnabled = scope.isHubdleSettingsEnabled(settings),
            )
        if (isEnabled) {
            settings.logLifecycle(data, NAME) { "Feature '$NAME' enabled" }
            settings.autoInclude(data)
        }
    }

    private fun Settings.autoInclude(data: HubdleSettingsAutoInclude) {
        val directories: List<File> = settingsDir.findBuildDirectories()
        val projects: Set<String> =
            directories.projects(settingsDir).map(String::toProjectPath).toSet() +
                data.includes().orNull.orEmpty().map(String::toProjectPath)
        val excludedProjects: Set<String> =
            data.excludes().orNull.orEmpty().map(String::toProjectPath).toSet()
        val builds: Set<String> =
            directories.builds(settingsDir).map(String::toIncludedBuildPath).toSet() +
                data.includedBuilds().orNull.orEmpty().map(String::toIncludedBuildPath)
        val excludedBuilds: Set<String> =
            data.excludedBuilds().orNull.orEmpty().map(String::toIncludedBuildPath).toSet()
        for (project: String in projects - excludedProjects) include(project)
        for (build: String in builds - excludedBuilds) includeBuild(build)
    }

    companion object {
        const val NAME: String = "autoInclude"
        const val PATH: String = "hubdle.settings.autoInclude"
    }
}
