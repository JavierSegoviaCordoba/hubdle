package hubdle.declarative.gradle.testkit

import hubdle.declarative.gradle.dsl.HubdleGradleTestKit
import hubdle.declarative.gradle.isEffectivelyEnabled
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleGradleTestKitReaction : Reaction<HubdleGradleTestKit, Project> {

    override fun on(data: HubdleGradleTestKit, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.pluginManager.apply(TEST_KIT_PLUGIN_ID)
        }
    }

    companion object {
        const val NAME: String = "testKit"
        const val PATH: String = "hubdle.gradle.testKit"
        internal const val TEST_KIT_PLUGIN_ID: String = "com.autonomousapps.testkit"
    }
}
