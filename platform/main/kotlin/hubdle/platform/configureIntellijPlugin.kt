package hubdle.platform

import java.io.File
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.artifacts.ArtifactView
import org.gradle.api.artifacts.Configuration
import org.gradle.api.artifacts.type.ArtifactTypeDefinition.ARTIFACT_TYPE_ATTRIBUTE
import org.gradle.api.attributes.AttributeContainer
import org.gradle.api.attributes.LibraryElements
import org.gradle.api.file.FileCollection
import org.gradle.api.file.FileSystemLocation
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.language.base.plugins.LifecycleBasePlugin.CHECK_TASK_NAME
import org.jetbrains.intellij.platform.gradle.TestFrameworkType
import org.jetbrains.intellij.platform.gradle.extensions.IntelliJPlatformDependenciesExtension
import org.jetbrains.intellij.platform.gradle.extensions.IntelliJPlatformExtension
import org.jetbrains.intellij.platform.gradle.extensions.IntelliJPlatformRepositoriesExtension
import org.jetbrains.intellij.platform.gradle.tasks.PatchPluginXmlTask
import org.jetbrains.intellij.platform.gradle.tasks.VerifyPluginTask

private const val INTELLIJ_PLATFORM_PLUGIN_ID: String = "org.jetbrains.intellij.platform"
private const val INTELLIJ_CHANGELOG_HTML: String = "intellijChangelogHtml"
private const val INTELLIJ_CHANGELOG_HTML_FILES: String = "intellijChangelogHtmlFiles"
private const val GENERATED_CHANGELOG_HTML_ATTRIBUTE: String = "generated-changelog-html"
private const val HTML: String = "html"
private const val NO_CHANGELOG_FOUND: String = "No changelog found"
private const val PATH_KEY: String = "path"
private const val ROOT: String = ":"

public class IntellijPlugin(
    public val sinceBuild: String,
    public val version: String,
    public val token: String,
    public val jetbrainsMarketplaceCertificateChain: String,
    public val jetbrainsMarketplaceKey: String,
    public val jetbrainsMarketplaceKeyPassphrase: String,
)

public fun Project.intellijPlugin(
    sinceBuild: Provider<String>,
    version: Provider<String>,
    token: Provider<String>,
    jetbrainsMarketplaceCertificateChain: Provider<String>,
    jetbrainsMarketplaceKey: Provider<String>,
    jetbrainsMarketplaceKeyPassphrase: Provider<String>,
): IntellijPlugin =
    IntellijPlugin(
        sinceBuild = valueOrProperty(sinceBuild, HubdleProperties.IntelliJ.SinceBuild),
        version = valueOrProperty(version, HubdleProperties.IntelliJ.Version),
        token = valueOrProperty(token, HubdleProperties.IntelliJ.Token),
        jetbrainsMarketplaceCertificateChain =
            valueOrProperty(
                jetbrainsMarketplaceCertificateChain,
                HubdleProperties.JetBrains.MarketplaceCertificateChain,
            ),
        jetbrainsMarketplaceKey =
            valueOrProperty(jetbrainsMarketplaceKey, HubdleProperties.JetBrains.MarketplaceKey),
        jetbrainsMarketplaceKeyPassphrase =
            valueOrProperty(
                jetbrainsMarketplaceKeyPassphrase,
                HubdleProperties.JetBrains.MarketplaceKeyPassphrase,
            ),
    )

public fun Project.configureIntellijPlugin(plugin: IntellijPlugin) {
    pluginManager.apply(INTELLIJ_PLATFORM_PLUGIN_ID)
    configureIntellijRepositories()
    configureIntellijDependencies(plugin)
    configureIntellijPlatform(plugin)
    configureChangeNotes()
    configureVerifyPlugin()
}

private fun Project.valueOrProperty(value: Provider<String>, property: String): String =
    value.orNull ?: findPropertyOrEnvironmentVariable(property, property).orEmpty()

private fun Project.configureIntellijRepositories() {
    repositories.mavenCentral()
    (repositories as ExtensionAware)
        .extensions
        .getByType(IntelliJPlatformRepositoriesExtension::class.java)
        .defaultRepositories()
}

private fun Project.configureIntellijDependencies(plugin: IntellijPlugin) {
    (dependencies as ExtensionAware).extensions.configure(
        IntelliJPlatformDependenciesExtension::class.java
    ) { intellijPlatform: IntelliJPlatformDependenciesExtension ->
        if (plugin.version.isNotBlank()) intellijPlatform.intellijIdea(plugin.version)
        intellijPlatform.testFramework(TestFrameworkType.Platform)
    }
}

private fun Project.configureIntellijPlatform(plugin: IntellijPlugin) {
    extensions.configure(IntelliJPlatformExtension::class.java) {
        intellij: IntelliJPlatformExtension ->
        intellij.pluginConfiguration.name.set(hubdleValue(HubdleProperties.Pom.Name))
        intellij.pluginConfiguration.ideaVersion.sinceBuild.setIfNotBlank(plugin.sinceBuild)
        intellij.publishing.token.setIfNotBlank(plugin.token)
        intellij.signing.certificateChain.setIfNotBlank(plugin.jetbrainsMarketplaceCertificateChain)
        intellij.signing.privateKey.setIfNotBlank(plugin.jetbrainsMarketplaceKey)
        intellij.signing.password.setIfNotBlank(plugin.jetbrainsMarketplaceKeyPassphrase)
    }
}

private fun Project.configureChangeNotes() {
    val changelogHtmlDependencies: Provider<out Configuration> =
        configurations.dependencyScope(INTELLIJ_CHANGELOG_HTML)
    val changelogHtml: Configuration =
        configurations
            .resolvable(INTELLIJ_CHANGELOG_HTML_FILES) { configuration: Configuration ->
                configuration.extendsFrom(changelogHtmlDependencies.get())
                configuration.attributes { attributes: AttributeContainer ->
                    attributes.attribute(
                        LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE,
                        objects.named(
                            LibraryElements::class.java,
                            GENERATED_CHANGELOG_HTML_ATTRIBUTE,
                        ),
                    )
                }
            }
            .get()
    dependencies.add(INTELLIJ_CHANGELOG_HTML, dependencies.project(mapOf(PATH_KEY to ROOT)))
    val changelogHtmlFiles: FileCollection =
        changelogHtml.incoming
            .artifactView { view: ArtifactView.ViewConfiguration ->
                view.isLenient = true
                view.attributes { attributes: AttributeContainer ->
                    attributes.attribute(ARTIFACT_TYPE_ATTRIBUTE, HTML)
                }
            }
            .files
    val changeNotes: Provider<String> =
        changelogHtmlFiles.elements.map { locations: Set<FileSystemLocation> ->
            locations.map(FileSystemLocation::getAsFile).firstOrNull(File::isFile)?.readText()
                ?: NO_CHANGELOG_FOUND
        }
    extensions.configure(IntelliJPlatformExtension::class.java) {
        intellij: IntelliJPlatformExtension ->
        intellij.pluginConfiguration.changeNotes.set(changeNotes)
    }
    tasks.withType(PatchPluginXmlTask::class.java).configureEach { task: PatchPluginXmlTask ->
        task.dependsOn(changelogHtmlFiles)
    }
}

private fun Project.configureVerifyPlugin() {
    tasks.named(CHECK_TASK_NAME).configure { check: Task ->
        check.dependsOn(tasks.withType(VerifyPluginTask::class.java))
    }
}

private fun Property<String>.setIfNotBlank(value: String) {
    if (value.isNotBlank()) set(value)
}
