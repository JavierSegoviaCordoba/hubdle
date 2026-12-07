package hubdle.declarative.kotlin.jvm

import hubdle.declarative.kotlin.jvm.dsl.HubdleKotlinJvm
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinJvmReaction : Reaction<HubdleKotlinJvm, Project> {

    override fun on(data: HubdleKotlinJvm, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureKotlinJvm(
                main = data.main(),
                test = data.test(),
                testFixtures = data.testFixtures(),
                testIntegration = data.testIntegration(),
                sourceSetDirectories = emptyMap(),
            )
            project.configureTestSourceSet(
                name = TEST_FUNCTIONAL,
                taskName = FUNCTIONAL_TEST,
                data = data.testFunctional(),
                hasTestFixtures = data.testFixtures().isPresent,
            )
        }
    }

    companion object {
        const val NAME: String = "jvm"
        const val PATH: String = "hubdle.kotlin.jvm"
        private const val TEST_FUNCTIONAL: String = "testFunctional"
        private const val FUNCTIONAL_TEST: String = "functionalTest"
    }
}
