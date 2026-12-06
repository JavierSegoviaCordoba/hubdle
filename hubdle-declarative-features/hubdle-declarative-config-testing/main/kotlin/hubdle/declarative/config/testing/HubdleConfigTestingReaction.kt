package hubdle.declarative.config.testing

import hubdle.declarative.config.testing.dsl.HubdleConfigTesting
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleConfigTestingReaction : Reaction<HubdleConfigTesting, Project> {

    override fun on(data: HubdleConfigTesting, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val testing: Testing =
                Testing(
                    options = data.options().get().toTestingOptions(),
                    maxParallelForks = data.maxParallelForks().orNull ?: defaultMaxParallelForks,
                    showStandardStreams = data.showStandardStreams().get(),
                    sharedTestKitDir = data.sharedTestKitDir().get(),
                )
            project.configureTesting(testing) { message: () -> String ->
                project.logLifecycle(data, NAME, message)
            }
        }
    }

    companion object {
        const val NAME: String = "testing"
        const val PATH: String = "hubdle.config.testing"
    }
}
