package hubdle.declarative.config.documentation.readme.badges

import hubdle.declarative.config.documentation.readme.HubdleConfigDocumentationReadmeReaction
import hubdle.declarative.config.documentation.readme.badges.dsl.HubdleConfigDocumentationReadmeBadges
import hubdle.platform.HubdleProperties.Pom
import hubdle.platform.HubdleProperties.Project.Name
import hubdle.platform.HubdleProperties.Sonar
import hubdle.platform.findGradleProperty
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.provider.Provider
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.gradle.kotlin.dsl.register

public class HubdleConfigDocumentationReadmeBadgesReaction :
    Reaction<HubdleConfigDocumentationReadmeBadges, Project> {

    override fun on(
        data: HubdleConfigDocumentationReadmeBadges,
        project: Project,
        scope: ReactionScope,
    ) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.registerWriteReadmeBadgesTask(data)
        }
    }

    private fun Project.registerWriteReadmeBadgesTask(data: HubdleConfigDocumentationReadmeBadges) {
        fun prop(name: String): Provider<String> = provider { findGradleProperty(name) }

        tasks.register<WriteReadmeBadgesTask>(WriteReadmeBadgesTask.NAME).configure {
            task: WriteReadmeBadgesTask ->
            task.projectGroup.set(group.toString())
            task.projectName.set(data.mainProjectName().orElse(prop(Name).orElse(name)))
            task.repoUrl.set(prop(Pom.Scm.Url).orElse(""))
            task.kotlinVersion.set(prop("kotlinVersion").orElse("unknown"))
            task.projectKey.set(prop(Sonar.ProjectKey).orElse(""))
            task.kotlinBadge.set(data.kotlin())
            task.mavenCentralBadge.set(data.mavenCentral())
            task.snapshotsBadge.set(data.snapshots())
            task.buildBadge.set(data.build())
            task.coverageBadge.set(data.coverage())
            task.qualityBadge.set(data.quality())
            task.techDebtBadge.set(data.techDebt())
        }
    }

    public companion object {
        public const val NAME: String = "badges"
        public const val PATH: String = "${HubdleConfigDocumentationReadmeReaction.PATH}.$NAME"
    }
}
