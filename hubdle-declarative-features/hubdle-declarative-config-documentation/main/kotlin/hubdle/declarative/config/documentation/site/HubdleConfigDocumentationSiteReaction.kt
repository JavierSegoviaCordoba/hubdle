package hubdle.declarative.config.documentation.site

import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentationSite
import hubdle.platform.HubdleProperties
import hubdle.platform.findPropertyOrEnvironmentVariable
import hubdle.platform.logLifecycle
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import ru.vyarus.gradle.plugin.mkdocs.MkdocsExtension

internal class HubdleConfigDocumentationSiteReaction :
    Reaction<HubdleConfigDocumentationSite, Project> {

    override fun on(data: HubdleConfigDocumentationSite, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureSite()
        }
    }

    private fun Project.configureSite() {
        if (this != rootProject) {
            throw GradleException(
                "`site` can be only used in the root project, and it is being applied in `$path`"
            )
        }
        pluginManager.apply(MKDOCS_BUILD_PLUGIN_ID)
        extensions.configure(MkdocsExtension::class.java) { mkdocs: MkdocsExtension ->
            mkdocs.strict = false
            mkdocs.sourcesDir = "$rootDir/build/.docs"
            mkdocs.buildDir = "$rootDir/build/docs"
            mkdocs.publish.docPath = "_site"
        }
        val preBuildSite: TaskProvider<PreBuildSiteTask> = PreBuildSiteTask.register(this)
        val qodanaProjectKey: String? = findPropertyOrEnvironmentVariable(QODANA, QODANA)
        val sonarProjectKey: String? = findPropertyOrEnvironmentVariable(SONAR, SONAR)
        preBuildSite.configure { task: PreBuildSiteTask ->
            task.projectsInfo.set(projectsInfo)
            task.qodana.convention(true)
            task.sonar.convention(true)
            if (qodanaProjectKey != null) task.qodanaProjectKey.convention(qodanaProjectKey)
            if (sonarProjectKey != null) task.sonarProjectId.convention(sonarProjectKey)
        }
        val buildSite: TaskProvider<BuildSiteTask> = BuildSiteTask.register(this)
        buildSite.configure { task: BuildSiteTask ->
            task.projectVersion.set(provider { "$version" })
            task.inputs.files(preBuildSite)
        }
        val mkdocsBuild: TaskProvider<Task> = tasks.named(MKDOCS_BUILD_TASK_NAME)
        mkdocsBuild.configure { task: Task -> task.dependsOn(preBuildSite) }
        buildSite.configure { task: BuildSiteTask -> task.dependsOn(mkdocsBuild) }
        pluginManager.withPlugin(DOKKA_PLUGIN_ID) { _: AppliedPlugin ->
            val dokkaGenerate: TaskProvider<Task> = tasks.named(DOKKA_GENERATE_TASK_NAME)
            dokkaGenerate.configure { task: Task -> task.dependsOn(mkdocsBuild) }
            buildSite.configure { task: BuildSiteTask -> task.dependsOn(dokkaGenerate) }
        }
    }

    companion object {
        const val NAME: String = "site"
        const val PATH: String = "hubdle.config.documentation.site"
        private const val MKDOCS_BUILD_PLUGIN_ID: String = "ru.vyarus.mkdocs-build"
        private const val MKDOCS_BUILD_TASK_NAME: String = "mkdocsBuild"
        private const val DOKKA_PLUGIN_ID: String = "org.jetbrains.dokka"
        private const val DOKKA_GENERATE_TASK_NAME: String = "dokkaGenerate"
        private const val QODANA: String = HubdleProperties.Analysis.Qodana.ProjectKey
        private const val SONAR: String = HubdleProperties.Analysis.Sonar.ProjectKey
    }
}
