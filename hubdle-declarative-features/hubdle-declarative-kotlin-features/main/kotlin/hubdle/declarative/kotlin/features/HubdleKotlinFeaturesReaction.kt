package hubdle.declarative.kotlin.features

import hubdle.declarative.kotlin.features.dsl.HubdleKotlinFeatures
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinFeaturesReaction : Reaction<HubdleKotlinFeatures, Project> {

    override fun on(data: HubdleKotlinFeatures, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
        }
    }

    companion object {
        const val NAME: String = "features"
        const val PATH: String = "hubdle.kotlin.features"
    }
}
