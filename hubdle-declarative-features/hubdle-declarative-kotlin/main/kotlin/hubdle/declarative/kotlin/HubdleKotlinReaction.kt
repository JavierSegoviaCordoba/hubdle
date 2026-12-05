package hubdle.declarative.kotlin

import hubdle.declarative.kotlin.dsl.HubdleKotlin
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

public class HubdleKotlinReaction : Reaction<HubdleKotlin, Project> {

    override fun on(data: HubdleKotlin, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
        }
    }

    public companion object {
        public const val NAME: String = "kotlin"
    }
}
