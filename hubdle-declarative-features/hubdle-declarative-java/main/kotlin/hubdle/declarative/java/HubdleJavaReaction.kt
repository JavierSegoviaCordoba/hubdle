package hubdle.declarative.java

import hubdle.declarative.java.dsl.HubdleJava
import hubdle.platform.KotlinSourceSetNames.FunctionalTest
import hubdle.platform.KotlinSourceSetNames.TestFunctional
import hubdle.platform.isFeatureEnabled
import hubdle.platform.isHubdleEnabled
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.file.Directory
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.SourceSet
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleJavaReaction : Reaction<HubdleJava, Project> {

    override fun on(data: HubdleJava, project: Project, scope: ReactionScope) {
        val isEnabled: Boolean =
            project.isFeatureEnabled(
                feature = data,
                path = PATH,
                parentEnabled = scope.isHubdleEnabled(project),
            )
        if (isEnabled) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.pluginManager.apply(JAVA_PLUGIN_ID)
            project.configureSourceSets()
        }
    }

    private fun Project.configureSourceSets() {
        val java: JavaPluginExtension = extensions.getByType(JavaPluginExtension::class.java)
        java.sourceSets.configureEach { sourceSet: SourceSet ->
            sourceSet.java.setSrcDirs(sourceDirectories(sourceSet.name, JAVA))
            sourceSet.resources.setSrcDirs(sourceDirectories(sourceSet.name, RESOURCES))
        }
    }

    private fun Project.sourceDirectories(name: String, type: String): List<Provider<Directory>> {
        val directory: String = if (name == FunctionalTest) TestFunctional else name
        return listOf(
            provider { layout.projectDirectory.dir("$directory/$type") },
            layout.buildDirectory.dir("$GENERATED/$directory/$type"),
        )
    }

    companion object {
        const val NAME: String = "java"
        const val PATH: String = "hubdle.java"
        private const val JAVA_PLUGIN_ID: String = "java"
        private const val GENERATED: String = "generated"
        private const val JAVA: String = "java"
        private const val RESOURCES: String = "resources"
    }
}
