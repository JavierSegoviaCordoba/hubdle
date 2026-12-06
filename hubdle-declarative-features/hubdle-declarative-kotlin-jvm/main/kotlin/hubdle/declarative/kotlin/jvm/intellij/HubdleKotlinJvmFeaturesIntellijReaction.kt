package hubdle.declarative.kotlin.jvm.intellij

import hubdle.declarative.kotlin.jvm.dsl.HubdleKotlinJvmFeaturesIntellij
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinJvmFeaturesIntellijReaction :
    Reaction<HubdleKotlinJvmFeaturesIntellij, Project> {

    override fun on(data: HubdleKotlinJvmFeaturesIntellij, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
        }
    }

    companion object {
        const val NAME: String = "intellij"
        const val PATH: String = "hubdle.kotlin.jvm.features.intellij"
    }
}
