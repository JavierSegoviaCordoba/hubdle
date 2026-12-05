package hubdle.declarative.config

import com.javiersc.kotlin.stdlib.isNotNullNorBlank
import hubdle.declarative.config.dsl.HubdleConfig
import hubdle.platform.HUBDLE_PATH
import hubdle.platform.HubdleProperties
import hubdle.platform.findGradleProperty
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

public class HubdleConfigReaction : Reaction<HubdleConfig, Project> {

    override fun on(data: HubdleConfig, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.setProjectGroup(data)
        }
    }

    private fun Project.setProjectGroup(data: HubdleConfig) {
        val groupFromProp: String? = findGradleProperty(HubdleProperties.Project.Group)
        val group: String? = data.group().orNull ?: groupFromProp
        if (group.isNotNullNorBlank()) {
            this.group = group
            logLifecycle(data, NAME) { "Project '$path' has changed the group to '${this.group}'" }
        } else {
            logLifecycle(data, NAME) {
                "Project '$path' is using the default project group '${this.group}'"
            }
        }
    }

    public companion object {
        public const val NAME: String = "config"
        public const val PATH: String = "$HUBDLE_PATH.$NAME"
    }
}
