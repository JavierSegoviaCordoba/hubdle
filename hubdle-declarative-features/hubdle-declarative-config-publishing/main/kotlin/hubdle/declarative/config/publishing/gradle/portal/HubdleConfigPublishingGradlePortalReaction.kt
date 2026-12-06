package hubdle.declarative.config.publishing.gradle.portal

import com.gradle.publish.PublishTask
import hubdle.declarative.config.publishing.CheckIsSemverTask
import hubdle.declarative.config.publishing.dsl.HubdleConfigPublishingGradlePortal
import hubdle.declarative.config.versioning.isTagPrefixProject
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleConfigPublishingGradlePortalReaction :
    Reaction<HubdleConfigPublishingGradlePortal, Project> {

    override fun on(
        data: HubdleConfigPublishingGradlePortal,
        project: Project,
        scope: ReactionScope,
    ) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureGradlePortalPublishing()
        }
    }

    private fun Project.configureGradlePortalPublishing() {
        pluginManager.withPlugin(JAVA_GRADLE_PLUGIN_ID) { _: AppliedPlugin ->
            pluginManager.apply(GRADLE_PLUGIN_PUBLISH_ID)
            tasks.withType(PublishTask::class.java).configureEach { task: PublishTask ->
                task.enabled = isTagPrefixProject()
                task.dependsOn(CheckIsSemverTask.NAME)
            }
        }
    }

    companion object {
        const val NAME: String = "gradlePortal"
        const val PATH: String = "hubdle.config.publishing.gradlePortal"
        private const val JAVA_GRADLE_PLUGIN_ID: String = "java-gradle-plugin"
        private const val GRADLE_PLUGIN_PUBLISH_ID: String = "com.gradle.plugin-publish"
    }
}
