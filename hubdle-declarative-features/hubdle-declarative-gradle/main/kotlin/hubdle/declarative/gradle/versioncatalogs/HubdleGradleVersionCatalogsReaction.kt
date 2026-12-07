package hubdle.declarative.gradle.versioncatalogs

import hubdle.declarative.gradle.dsl.HubdleGradleVersionCatalogs
import hubdle.declarative.gradle.isEffectivelyEnabled
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.initialization.dsl.VersionCatalogBuilder
import org.gradle.api.plugins.catalog.CatalogPluginExtension
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleGradleVersionCatalogsReaction :
    Reaction<HubdleGradleVersionCatalogs, Project> {

    override fun on(data: HubdleGradleVersionCatalogs, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.pluginManager.apply(VERSION_CATALOG_PLUGIN_ID)
            val toml: String? = data.toml().orNull
            if (toml != null) {
                val catalog: CatalogPluginExtension =
                    project.extensions.getByType(CatalogPluginExtension::class.java)
                catalog.versionCatalog { builder: VersionCatalogBuilder ->
                    builder.from(project.files(toml))
                }
                project.logLifecycle(data, NAME) {
                    "Project '${project.path}' publishes the version catalog '$toml'"
                }
            }
        }
    }

    companion object {
        const val NAME: String = "versionCatalogs"
        const val PATH: String = "hubdle.gradle.versionCatalogs"
        private const val VERSION_CATALOG_PLUGIN_ID: String = "version-catalog"
    }
}
