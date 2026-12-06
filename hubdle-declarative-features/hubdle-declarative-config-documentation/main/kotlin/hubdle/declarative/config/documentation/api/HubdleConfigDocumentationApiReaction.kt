package hubdle.declarative.config.documentation.api

import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentationApi
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.dokka.gradle.DokkaExtension
import org.jetbrains.dokka.gradle.engine.parameters.DokkaSourceSetSpec

internal class HubdleConfigDocumentationApiReaction :
    Reaction<HubdleConfigDocumentationApi, Project> {

    override fun on(data: HubdleConfigDocumentationApi, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureDokka()
            project.mergeDokkaIntoRootProject()
        }
    }

    private fun Project.configureDokka() {
        pluginManager.apply(DOKKA_PLUGIN_ID)
        extensions.configure(DokkaExtension::class.java) { dokka: DokkaExtension ->
            dokka.dokkaSourceSets.configureEach { sourceSet: DokkaSourceSetSpec ->
                val includes: List<String> = INCLUDES.filter { include: String ->
                    projectDir.resolve(include).exists()
                }
                if (includes.isNotEmpty()) sourceSet.includes.from(includes)
            }
        }
    }

    private fun Project.mergeDokkaIntoRootProject() {
        if (this == rootProject) return
        rootProject.pluginManager.withPlugin(DOKKA_PLUGIN_ID) { _: AppliedPlugin ->
            rootProject.dependencies.add(
                DOKKA_CONFIGURATION,
                rootProject.dependencies.project(mapOf("path" to path)),
            )
        }
    }

    companion object {
        const val NAME: String = "api"
        const val PATH: String = "hubdle.config.documentation.api"
        private const val DOKKA_PLUGIN_ID: String = "org.jetbrains.dokka"
        private const val DOKKA_CONFIGURATION: String = "dokka"
        private val INCLUDES: List<String> = listOf("MODULE.md", "README.md")
    }
}
