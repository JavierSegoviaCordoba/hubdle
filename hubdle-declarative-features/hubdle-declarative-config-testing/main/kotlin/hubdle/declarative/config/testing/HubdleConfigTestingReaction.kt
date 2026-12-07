package hubdle.declarative.config.testing

import hubdle.declarative.config.testing.dsl.HubdleConfigTesting
import hubdle.declarative.config.testing.dsl.HubdleTestingRetry
import hubdle.declarative.config.testing.dsl.TestingOptions as TestingOptionsData
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.provider.Provider
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleConfigTestingReaction : Reaction<HubdleConfigTesting, Project> {

    override fun on(data: HubdleConfigTesting, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val testing: Provider<Testing> = project.provider {
                Testing(
                    options =
                        data
                            .options()
                            .map(TestingOptionsData::toTestingOptions)
                            .getOrElse(project.defaultTestingOptions),
                    maxParallelForks = data.maxParallelForks().orNull ?: defaultMaxParallelForks,
                    showStandardStreams = data.showStandardStreams().get(),
                    sharedTestKitDir = data.sharedTestKitDir().get(),
                )
            }
            project.configureTesting(testing) { message: () -> String ->
                project.logLifecycle(data, NAME, message)
            }
            val retry: HubdleTestingRetry? = data.retry().orNull
            if (retry != null) {
                project.configureTestingRetry(retry) { message: () -> String ->
                    project.logLifecycle(data, NAME, message)
                }
            }
        }
    }

    companion object {
        const val NAME: String = "testing"
        const val PATH: String = "hubdle.config.testing"
    }
}
