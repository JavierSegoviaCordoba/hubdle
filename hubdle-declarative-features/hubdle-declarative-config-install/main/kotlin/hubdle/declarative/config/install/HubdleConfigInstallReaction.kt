package hubdle.declarative.config.install

import hubdle.declarative.config.install.dsl.HubdleConfigInstall
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleConfigInstallReaction : Reaction<HubdleConfigInstall, Project> {

    override fun on(data: HubdleConfigInstall, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
        }
    }

    companion object {
        const val NAME: String = "install"
        const val PATH: String = "hubdle.config.install"
    }
}
