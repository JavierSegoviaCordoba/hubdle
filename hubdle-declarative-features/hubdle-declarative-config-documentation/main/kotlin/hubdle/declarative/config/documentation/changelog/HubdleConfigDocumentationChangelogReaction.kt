package hubdle.declarative.config.documentation.changelog

import com.javiersc.semver.project.gradle.plugin.SemverExtension
import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentationChangelog
import hubdle.platform.HubdleProperties
import hubdle.platform.findGradleProperty
import hubdle.platform.findPropertyOrEnvironmentVariable
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.artifacts.Configuration
import org.gradle.api.artifacts.ConfigurationPublications
import org.gradle.api.attributes.AttributeContainer
import org.gradle.api.attributes.LibraryElements
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.changelog.Changelog as JetbrainsChangelog
import org.jetbrains.changelog.ChangelogPluginExtension
import org.jetbrains.changelog.tasks.BaseChangelogTask
import org.jetbrains.changelog.tasks.PatchChangelogTask

internal class HubdleConfigDocumentationChangelogReaction :
    Reaction<HubdleConfigDocumentationChangelog, Project> {

    override fun on(
        data: HubdleConfigDocumentationChangelog,
        project: Project,
        scope: ReactionScope,
    ) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureChangelog()
        }
    }

    private fun Project.configureChangelog() {
        pluginManager.apply(CHANGELOG_PLUGIN_ID)
        extensions.configure(ChangelogPluginExtension::class.java) {
            changelog: ChangelogPluginExtension ->
            val repositoryUrl: String? = findPropertyOrEnvironmentVariable(SCM_URL, SCM_URL)
            if (repositoryUrl != null) changelog.repositoryUrl.set(repositoryUrl)
            changelog.groups.set(GROUPS)
            changelog.combinePreReleases.set(false)
            changelog.versionPrefix.set(provider { semverTagPrefix() })
        }
        val applyFormat: TaskProvider<ApplyFormatChangelogTask> =
            ApplyFormatChangelogTask.register(this)
        tasks.withType(BaseChangelogTask::class.java).configureEach { task: BaseChangelogTask ->
            task.enabled = isTagPrefixProject()
        }
        pluginManager.withPlugin(CHANGELOG_PLUGIN_ID) { _: AppliedPlugin ->
            val patchChangelog: TaskProvider<PatchChangelogTask> =
                tasks.named(PATCH_CHANGELOG, PatchChangelogTask::class.java)
            patchChangelog.configure { task: PatchChangelogTask ->
                task.enabled = isTagPrefixProject()
                task.finalizedBy(applyFormat)
            }
            MergeChangelogTask.register(this).configure { task: MergeChangelogTask ->
                task.enabled = isTagPrefixProject()
                task.mustRunAfter(patchChangelog)
                task.finalizedBy(applyFormat)
            }
            AddChangelogItemTask.register(this).configure { task: AddChangelogItemTask ->
                task.enabled = isTagPrefixProject()
                task.finalizedBy(applyFormat)
            }
            val generateChangelogHtml: TaskProvider<GenerateChangelogHtmlTask> =
                GenerateChangelogHtmlTask.register(this)
            generateChangelogHtml.configure { task: GenerateChangelogHtmlTask ->
                task.enabled = isTagPrefixProject()
                task.html.set(provider { currentVersionHtml() })
            }
            createGeneratedChangelogHtmlConfiguration(generateChangelogHtml)
        }
    }

    private fun Project.currentVersionHtml(): String {
        val changelog: ChangelogPluginExtension =
            extensions.getByType(ChangelogPluginExtension::class.java)
        val item: JetbrainsChangelog.Item =
            changelog.getOrNull("$version") ?: return CHANGELOG_NOT_FOUND
        return changelog.renderItem(item, JetbrainsChangelog.OutputType.HTML)
    }

    private fun Project.createGeneratedChangelogHtmlConfiguration(
        generateChangelogHtml: TaskProvider<GenerateChangelogHtmlTask>
    ) {
        configurations.consumable(GENERATED_CHANGELOG_HTML) { configuration: Configuration ->
            configuration.attributes { attributes: AttributeContainer ->
                attributes.attribute(
                    LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE,
                    objects.named(LibraryElements::class.java, GENERATED_CHANGELOG_HTML_ATTRIBUTE),
                )
            }
            configuration.outgoing { publications: ConfigurationPublications ->
                publications.artifact(generateChangelogHtml)
            }
        }
    }

    private fun Project.semverTagPrefix(): String =
        extensions.findByType(SemverExtension::class.java)?.tagPrefix?.orNull.orEmpty()

    private fun Project.isTagPrefixProject(): Boolean {
        val semver: SemverExtension =
            extensions.findByType(SemverExtension::class.java) ?: return true
        val tagPrefix: String = findGradleProperty(HubdleProperties.Semver.TagPrefix).orEmpty()
        return semver.tagPrefix.orNull.orEmpty() == tagPrefix
    }

    companion object {
        const val NAME: String = "changelog"
        const val PATH: String = "hubdle.config.documentation.changelog"
        const val GENERATED_CHANGELOG_HTML: String = "generatedChangelogHtml"
        const val GENERATED_CHANGELOG_HTML_ATTRIBUTE: String = "generated-changelog-html"
        private const val CHANGELOG_PLUGIN_ID: String = "org.jetbrains.changelog"
        private const val PATCH_CHANGELOG: String = "patchChangelog"
        private const val SCM_URL: String = HubdleProperties.Pom.ScmUrl
        private const val CHANGELOG_NOT_FOUND: String = "Changelog not found"
        private val GROUPS: List<String> =
            listOf("Added", "Changed", "Deprecated", "Fixed", "Removed", "Updated")
    }
}
