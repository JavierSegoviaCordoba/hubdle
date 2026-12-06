package hubdle.declarative.config.publishing.maven

import hubdle.declarative.config.publishing.dsl.HubdleConfigPublishingMaven
import hubdle.declarative.config.publishing.dsl.MavenRepository as MavenRepositoryData
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleConfigPublishingMavenReaction :
    Reaction<HubdleConfigPublishingMaven, Project> {

    override fun on(data: HubdleConfigPublishingMaven, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val repositories: List<MavenRepository> =
                data.repositories().orNull.orEmpty().map { repository: MavenRepositoryData ->
                    MavenRepository(name = repository.name().get(), url = repository.url().get())
                }
            project.configureMavenPublishing(repositories)
        }
    }

    companion object {
        const val NAME: String = "maven"
        const val PATH: String = "hubdle.config.publishing.maven"
    }
}
