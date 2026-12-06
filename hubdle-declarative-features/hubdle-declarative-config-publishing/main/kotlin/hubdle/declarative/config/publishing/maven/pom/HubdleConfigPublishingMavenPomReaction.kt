package hubdle.declarative.config.publishing.maven.pom

import hubdle.declarative.config.publishing.dsl.HubdleConfigPublishingMavenPom
import hubdle.declarative.config.publishing.maven.pomOverrides
import hubdle.platform.HubdleProperties
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.provider.Provider
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleConfigPublishingMavenPomReaction :
    Reaction<HubdleConfigPublishingMavenPom, Project> {

    override fun on(data: HubdleConfigPublishingMavenPom, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val values: Map<String, Provider<String>> =
                mapOf(
                    HubdleProperties.Pom.Name to data.name(),
                    HubdleProperties.Pom.Description to data.description(),
                    HubdleProperties.Pom.Url to data.url(),
                    HubdleProperties.Pom.LicenseName to data.licenseName(),
                    HubdleProperties.Pom.LicenseUrl to data.licenseUrl(),
                    HubdleProperties.Pom.DeveloperId to data.developerId(),
                    HubdleProperties.Pom.DeveloperName to data.developerName(),
                    HubdleProperties.Pom.DeveloperEmail to data.developerEmail(),
                    HubdleProperties.Pom.ScmUrl to data.scmUrl(),
                    HubdleProperties.Pom.ScmConnection to data.scmConnection(),
                    HubdleProperties.Pom.ScmDeveloperConnection to data.scmDeveloperConnection(),
                )
            values.forEach { (name: String, value: Provider<String>) ->
                val presentValue: String? = value.orNull
                if (presentValue != null) project.pomOverrides.values[name] = presentValue
            }
        }
    }

    companion object {
        const val NAME: String = "pom"
        const val PATH: String = "hubdle.config.publishing.maven.pom"
    }
}
