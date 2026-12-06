package hubdle.declarative.kotlin.gradle

import hubdle.declarative.kotlin.gradle.dsl.HubdleKotlinGradleLibrary
import hubdle.declarative.kotlin.jvm.configureKotlinJvm
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinGradleLibraryReaction : Reaction<HubdleKotlinGradleLibrary, Project> {

    override fun on(data: HubdleKotlinGradleLibrary, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureKotlinJvm(
                main = data.main(),
                test = data.test(),
                testFixtures = data.testFixtures(),
                testIntegration = data.testIntegration(),
                sourceSetDirectories = emptyMap(),
            )
            project.pluginManager.apply(TEST_KIT_PLUGIN_ID)
            project.logLifecycle(data, NAME) {
                "Project '${project.path}' is published to the functional tests repository"
            }
        }
    }

    companion object {
        const val NAME: String = "gradleLibrary"
        const val PATH: String = "hubdle.kotlin.gradleLibrary"
        internal const val TEST_KIT_PLUGIN_ID: String = "com.autonomousapps.testkit"
    }
}
