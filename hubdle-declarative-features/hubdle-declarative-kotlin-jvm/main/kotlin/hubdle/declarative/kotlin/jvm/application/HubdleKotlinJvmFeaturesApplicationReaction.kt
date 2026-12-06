package hubdle.declarative.kotlin.jvm.application

import hubdle.declarative.kotlin.jvm.dsl.HubdleKotlinJvmFeaturesApplication
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.plugins.JavaApplication
import org.gradle.api.provider.Provider
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinJvmFeaturesApplicationReaction :
    Reaction<HubdleKotlinJvmFeaturesApplication, Project> {

    override fun on(
        data: HubdleKotlinJvmFeaturesApplication,
        project: Project,
        scope: ReactionScope,
    ) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.pluginManager.apply(APPLICATION_PLUGIN_ID)
            val mainClass: Provider<String> = data.mainClass()
            project.extensions.configure(JavaApplication::class.java) { application: JavaApplication
                ->
                application.mainClass.set(mainClass)
            }
        }
    }

    companion object {
        const val NAME: String = "application"
        const val PATH: String = "hubdle.kotlin.jvm.features.application"
        private const val APPLICATION_PLUGIN_ID: String = "application"
    }
}
