package hubdle.declarative.config.documentation.readme.badges

import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentationReadmeBadges
import hubdle.platform.HubdleProperties
import hubdle.platform.findPropertyOrEnvironmentVariable
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.plugin.getKotlinPluginVersion

internal class HubdleConfigDocumentationReadmeBadgesReaction :
    Reaction<HubdleConfigDocumentationReadmeBadges, Project> {

    override fun on(
        data: HubdleConfigDocumentationReadmeBadges,
        project: Project,
        scope: ReactionScope,
    ) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureReadmeBadges(data)
        }
    }

    private fun Project.configureReadmeBadges(data: HubdleConfigDocumentationReadmeBadges) {
        val mainProjectName: String =
            data.mainProjectName().orNull
                ?: findPropertyOrEnvironmentVariable(MAIN_PROJECT_NAME, MAIN_PROJECT_NAME)
                ?: name
        val repoUrl: String = findPropertyOrEnvironmentVariable(SCM_URL, SCM_URL).orEmpty()
        val projectKey: String =
            findPropertyOrEnvironmentVariable(SONAR_PROJECT_KEY, SONAR_PROJECT_KEY).orEmpty()
        WriteReadmeBadgesTask.register(this).configure { task: WriteReadmeBadgesTask ->
            task.projectGroup.set(provider { "$group" })
            task.projectName.set(mainProjectName)
            task.repoUrl.set(repoUrl)
            task.kotlinVersion.set(getKotlinPluginVersion())
            task.kotlinBadge.set(data.kotlin())
            task.mavenCentralBadge.set(data.mavenCentral())
            task.snapshotsBadge.set(data.snapshots())
            task.buildBadge.set(data.build())
            task.coverageBadge.set(data.coverage())
            task.qualityBadge.set(data.quality())
            task.techDebtBadge.set(data.techDebt())
            task.projectKey.set(projectKey)
        }
    }

    companion object {
        const val NAME: String = "badges"
        const val PATH: String = "hubdle.config.documentation.readme.badges"
        private const val MAIN_PROJECT_NAME: String = HubdleProperties.Project.MainProjectName
        private const val SCM_URL: String = HubdleProperties.Pom.ScmUrl
        private const val SONAR_PROJECT_KEY: String = HubdleProperties.Analysis.Sonar.ProjectKey
    }
}
