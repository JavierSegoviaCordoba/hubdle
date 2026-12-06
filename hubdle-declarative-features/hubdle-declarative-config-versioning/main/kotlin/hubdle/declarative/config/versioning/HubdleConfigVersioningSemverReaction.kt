package hubdle.declarative.config.versioning

import com.javiersc.semver.project.gradle.plugin.SemverExtension
import hubdle.declarative.config.versioning.dsl.HubdleConfigVersioningSemver
import hubdle.platform.HubdleProperties
import hubdle.platform.findGradleProperty
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleConfigVersioningSemverReaction :
    Reaction<HubdleConfigVersioningSemver, Project> {

    override fun on(data: HubdleConfigVersioningSemver, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureSemver(data)
        }
    }

    private fun Project.configureSemver(data: HubdleConfigVersioningSemver) {
        pluginManager.apply(SEMVER_PLUGIN_ID)
        val tagPrefix: String = data.tagPrefix().orNull ?: defaultTagPrefix()
        extensions.configure(SemverExtension::class.java) { semver: SemverExtension ->
            semver.tagPrefix.set(tagPrefix)
        }
        logLifecycle(data, NAME) { "Project '$path' has set the tag prefix to '$tagPrefix'" }
    }

    private fun Project.defaultTagPrefix(): String =
        if (this == rootProject) findGradleProperty(HubdleProperties.Semver.TagPrefix).orEmpty()
        else ""

    companion object {
        const val NAME: String = "semver"
        const val PATH: String = "hubdle.config.versioning.semver"
        private const val SEMVER_PLUGIN_ID: String = "com.javiersc.semver"
    }
}
