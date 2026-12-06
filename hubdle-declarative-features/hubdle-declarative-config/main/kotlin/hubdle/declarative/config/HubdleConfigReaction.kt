package hubdle.declarative.config

import com.javiersc.kotlin.stdlib.isNotNullNorBlank
import hubdle.declarative.config.dsl.HubdleConfig
import hubdle.platform.HubdleProperties
import hubdle.platform.findGradleProperty
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleConfigReaction : Reaction<HubdleConfig, Project> {

    override fun on(data: HubdleConfig, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.setProjectGroup(data)
        }
    }

    private fun Project.setProjectGroup(data: HubdleConfig) {
        val group: String? =
            data.group().orNull ?: findGradleProperty(HubdleProperties.Project.Group)
        if (group.isNotNullNorBlank()) {
            this.group = group
            logLifecycle(data, NAME) { "Project '$path' has changed the group to '$group'" }
        }
    }

    companion object {
        const val NAME: String = "config"
        const val PATH: String = "hubdle.config"
    }
}
