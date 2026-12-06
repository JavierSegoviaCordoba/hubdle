package hubdle.declarative.settings.versioncatalog

import hubdle.declarative.settings.dsl.HubdleSettingsVersionCatalog
import hubdle.declarative.settings.isHubdleSettingsEnabled
import hubdle.platform.isFeatureEnabled
import hubdle.platform.logLifecycle
import java.io.File
import org.gradle.api.artifacts.MutableVersionConstraint
import org.gradle.api.initialization.Settings
import org.gradle.api.initialization.dsl.VersionCatalogBuilder
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleSettingsVersionCatalogReaction :
    Reaction<HubdleSettingsVersionCatalog, Settings> {

    override fun on(data: HubdleSettingsVersionCatalog, settings: Settings, scope: ReactionScope) {
        val isEnabled: Boolean =
            settings.isFeatureEnabled(
                feature = data,
                path = PATH,
                parentEnabled = scope.isHubdleSettingsEnabled(settings),
            )
        if (isEnabled) {
            settings.logLifecycle(data, NAME) { "Feature '$NAME' enabled" }
            settings.registerHubdleCatalog(data)
            settings.registerGradleDirectoryCatalogs()
        }
    }

    private fun Settings.registerHubdleCatalog(data: HubdleSettingsVersionCatalog) {
        val version: String = data.version().get()
        val replaceVersions: Map<String, String> = data.replaceVersions().orNull.orEmpty()
        val replaceStrictVersions: Map<String, String> =
            data.replaceStrictVersions().orNull.orEmpty()
        dependencyResolutionManagement.versionCatalogs.register(HUBDLE) {
            builder: VersionCatalogBuilder ->
            builder.from("$HUBDLE_VERSION_CATALOG:$version")
            for ((alias: String, replacement: String) in replaceVersions) {
                builder.version(alias, replacement)
            }
            for ((alias: String, replacement: String) in replaceStrictVersions) {
                builder.version(alias) { constraint: MutableVersionConstraint ->
                    constraint.strictly(replacement)
                }
            }
        }
    }

    private fun Settings.registerGradleDirectoryCatalogs() {
        val catalogs: List<File> =
            settingsDir.resolve(GRADLE).listFiles().orEmpty().filter { file: File ->
                file.isFile && file.catalogName.isNotBlank()
            }
        for (catalog: File in catalogs) {
            dependencyResolutionManagement.versionCatalogs.register(catalog.catalogName) {
                builder: VersionCatalogBuilder ->
                builder.from(layout.settingsDirectory.files(catalog))
            }
        }
    }

    private val File.catalogName: String
        get() {
            val prefix: String =
                when {
                    name.endsWith(DASH_LIBS_VERSIONS_TOML) ->
                        name.removeSuffix(DASH_LIBS_VERSIONS_TOML)
                    name.endsWith(DOT_LIBS_VERSIONS_TOML) ->
                        name.removeSuffix(DOT_LIBS_VERSIONS_TOML)
                    else -> ""
                }
            return if (prefix.isBlank()) "" else "$prefix$LIBS"
        }

    companion object {
        const val NAME: String = "versionCatalog"
        const val PATH: String = "hubdle.settings.versionCatalog"
        private const val HUBDLE: String = "hubdle"
        private const val HUBDLE_VERSION_CATALOG: String =
            "com.javiersc.hubdle:hubdle-version-catalog"
        private const val GRADLE: String = "gradle"
        private const val LIBS: String = "Libs"
        private const val DASH_LIBS_VERSIONS_TOML: String = "-libs.versions.toml"
        private const val DOT_LIBS_VERSIONS_TOML: String = ".libs.versions.toml"
    }
}
