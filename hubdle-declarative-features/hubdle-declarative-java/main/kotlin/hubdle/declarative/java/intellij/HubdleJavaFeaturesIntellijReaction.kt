package hubdle.declarative.java.intellij

import hubdle.declarative.java.dsl.HubdleJavaFeaturesIntellij
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleJavaFeaturesIntellijReaction : Reaction<HubdleJavaFeaturesIntellij, Project> {

    override fun on(data: HubdleJavaFeaturesIntellij, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
        }
    }

    companion object {
        const val NAME: String = "intellij"
        const val PATH: String = "hubdle.java.features.intellij"
    }
}
