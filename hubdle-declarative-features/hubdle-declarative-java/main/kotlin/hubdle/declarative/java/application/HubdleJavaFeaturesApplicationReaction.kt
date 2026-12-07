package hubdle.declarative.java.application

import hubdle.declarative.java.dsl.HubdleJavaFeaturesApplication
import hubdle.declarative.java.isHubdleJavaFeaturesEnabled
import hubdle.platform.configureJavaApplication
import hubdle.platform.isFeatureEnabled
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleJavaFeaturesApplicationReaction :
    Reaction<HubdleJavaFeaturesApplication, Project> {

    override fun on(data: HubdleJavaFeaturesApplication, project: Project, scope: ReactionScope) {
        val isEnabled: Boolean =
            project.isFeatureEnabled(
                feature = data,
                path = PATH,
                parentEnabled = scope.isHubdleJavaFeaturesEnabled(project),
            )
        if (isEnabled) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureJavaApplication(data.mainClass())
        }
    }

    companion object {
        const val NAME: String = "application"
        const val PATH: String = "hubdle.java.features.application"
    }
}
