package hubdle.declarative.config.analysis.sonar

import hubdle.declarative.config.analysis.sonar.dsl.HubdleConfigAnalysisSonar
import hubdle.platform.PluginIds
import hubdle.platform.applyPlugin
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.gradle.kotlin.dsl.configure
import org.sonarqube.gradle.SonarExtension
import org.sonarqube.gradle.SonarProperties

public class HubdleConfigAnalysisSonarReaction : Reaction<HubdleConfigAnalysisSonar, Project> {

    override fun on(data: HubdleConfigAnalysisSonar, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureSonar(data)
        }
    }

    private fun Project.configureSonar(data: HubdleConfigAnalysisSonar) {
        applyPlugin(PluginIds.Sonarqube)

        configure<SonarExtension> {
            isSkipProject = false
            properties { properties: SonarProperties ->
                fun prop(key: String, value: Any) = properties.property("sonar.$key", value)
                prop("host.url", data.hostUrl().orNull ?: DEFAULT_HOST_URL)
                prop("token", data.token().orNull.orEmpty())
                prop("organization", data.organization().orNull.orEmpty())
                prop("projectKey", data.projectKey().orNull.orEmpty())
                prop("projectName", data.projectName().orNull.orEmpty())
                for ((key: String, value: Any?) in properties.properties) {
                    if (key != "token" && key != "projectKey") {
                        logLifecycle(data, NAME) { "Sonar property '$key' set to '$value'" }
                    }
                }
            }
        }
    }

    public companion object {
        public const val NAME: String = "sonar"
        public const val DEFAULT_HOST_URL: String = "https://sonarcloud.io"
    }
}
