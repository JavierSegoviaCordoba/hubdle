package hubdle.declarative.config.explicit.api

import hubdle.declarative.config.explicit.api.dsl.ExplicitApiMode as ExplicitApiModeData
import hubdle.declarative.config.explicit.api.dsl.HubdleConfigExplicitApi
import hubdle.platform.logLifecycle
import hubdle.platform.withKotlin
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.ExplicitApiMode
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension

internal class HubdleConfigExplicitApiReaction : Reaction<HubdleConfigExplicitApi, Project> {

    override fun on(data: HubdleConfigExplicitApi, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureExplicitApi(data)
        }
    }

    private fun Project.configureExplicitApi(data: HubdleConfigExplicitApi) {
        val mode: ExplicitApiModeData = data.mode().get()
        logLifecycle(data, NAME) { "Project '$path' has set the explicit API mode to '$mode'" }
        withKotlin { kotlin: KotlinProjectExtension ->
            kotlin.explicitApi = mode.toExplicitApiMode()
        }
    }

    companion object {
        const val NAME: String = "explicitApi"
        const val PATH: String = "hubdle.config.explicitApi"
    }
}

private fun ExplicitApiModeData.toExplicitApiMode(): ExplicitApiMode =
    when (this) {
        ExplicitApiModeData.strict -> ExplicitApiMode.Strict
        ExplicitApiModeData.warning -> ExplicitApiMode.Warning
        ExplicitApiModeData.disabled -> ExplicitApiMode.Disabled
    }
