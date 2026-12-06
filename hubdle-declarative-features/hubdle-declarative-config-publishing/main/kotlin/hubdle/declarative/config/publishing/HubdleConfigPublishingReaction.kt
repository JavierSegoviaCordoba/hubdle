package hubdle.declarative.config.publishing

import hubdle.declarative.config.publishing.dsl.HubdleConfigPublishing
import hubdle.platform.HubdleProperties
import hubdle.platform.findBooleanPropertyOrEnvironmentVariable
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleConfigPublishingReaction : Reaction<HubdleConfigPublishing, Project> {

    override fun on(data: HubdleConfigPublishing, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val publishNonSemver: Boolean =
                data.publishNonSemver().orNull ?: project.publishNonSemverProperty()
            CheckIsSemverTask.register(project).configure { task: CheckIsSemverTask ->
                task.publishNonSemver.set(publishNonSemver)
            }
        }
    }

    private fun Project.publishNonSemverProperty(): Boolean =
        findBooleanPropertyOrEnvironmentVariable(NON_SEMVER, NON_SEMVER) ?: false

    companion object {
        const val NAME: String = "publishing"
        const val PATH: String = "hubdle.config.publishing"
        private const val NON_SEMVER: String = HubdleProperties.Publishing.NonSemver
    }
}
