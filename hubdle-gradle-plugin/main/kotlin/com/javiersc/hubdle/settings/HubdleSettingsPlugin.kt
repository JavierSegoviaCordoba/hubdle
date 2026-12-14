package com.javiersc.hubdle.settings

import GoogleMavenCentralMirror
import JetBrainsComposeDevRepo
import JetBrainsKotlinBootstrapRepo
import JetBrainsKotlinDevRepo
import SonatypeSnapshotsRepo
import com.gradle.develocity.agent.gradle.DevelocityConfiguration
import com.javiersc.gradle.properties.extensions.getBooleanProperty
import com.javiersc.gradle.properties.extensions.getStringProperty
import com.javiersc.gradle.properties.extensions.provider
import com.javiersc.hubdle.project.extensions._internal.hubdleCatalog
import com.javiersc.hubdle.project.extensions._internal.library
import com.javiersc.hubdle.project.extensions.config.HubdleConfigExtension.ProjectConfig
import com.javiersc.hubdle.project.extensions.kotlin.compiler.devkit._internal.DevKitProperty
import com.javiersc.hubdle.project.extensions.shared.PluginId
import com.javiersc.hubdle.project.extensions.shared._internal.KoverAggregation
import com.javiersc.hubdle.project.tasks._internal.lifecycle.TestsTask
import com.javiersc.hubdle.settings.extensions.extractedBuildProjects
import com.javiersc.hubdle.settings.extensions.extractedProjects
import com.javiersc.hubdle.settings.tasks.GenerateHubdleCatalogTask
import googleMavenCentral
import java.io.File
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.kover.gradle.aggregation.settings.dsl.KoverSettingsExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.ModuleIdentifier
import org.gradle.api.artifacts.dsl.RepositoryHandler
import org.gradle.api.initialization.ProjectDescriptor
import org.gradle.api.initialization.Settings
import org.gradle.api.model.ObjectFactory
import org.gradle.api.plugins.BasePlugin
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.TaskCollection
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.create
import org.gradle.kotlin.dsl.findByType
import org.gradle.kotlin.dsl.maven
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.the
import org.gradle.language.base.plugins.LifecycleBasePlugin.ASSEMBLE_TASK_NAME

public open class HubdleSettingsPlugin @Inject constructor(private val objects: ObjectFactory) :
    Plugin<Settings> {

    override fun apply(target: Settings) {
        target.enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

        target.pluginManager.apply(PluginId.JetbrainsKotlinxKoverAggregation.id)
        target.extensions.create<HubdleSettingsExtension>(
            "hubdleSettings",
            target.the<KoverSettingsExtension>(),
        )

        target.configureRootProjectName()
        target.configureRepositories()
        target.configureCompilerPluginDevKit()
        target.configureGradleDevelocity()
        target.configureCoverage()

        target.gradle.settingsEvaluated { settings ->
            target.createHubdleVersionCatalog()
            target.configureHubdleCatalogTask()
            target.useHubdleOnAllProjects()
            settings.configureAutoInclude()
            settings.configureAutoIncludeVersionCatalogs(objects)
            settings.configureDokkaAggregation()
        }
    }

    private val Settings.hubdleExtension: HubdleSettingsExtension
        get() = the()

    private fun Settings.configureRootProjectName() {
        val rootProjectName: Provider<String> = provider {
            getStringProperty(ProjectConfig.rootProjectName).orNull ?: ""
        }
        hubdleExtension.rootProjectName.set(rootProjectName)
        rootProject.name = hubdleExtension.rootProjectName.get()
    }

    private fun Settings.createHubdleVersionCatalog() {
        if (hubdleSettings.catalog.isEnabled.orNull == false) return

        val catalogFile: String? = providers.gradleProperty(HubdleCatalogFileProperty).orNull
        dependencyResolutionManagement.versionCatalogs.register("hubdle") { builder ->
            if (catalogFile != null) {
                builder.from(objects.fileCollection().from(catalogFile))
            } else {
                val hubdleCatalogVersion: String = hubdleSettings.catalog.version.get()
                builder.from("com.javiersc.hubdle:hubdle-version-catalog:$hubdleCatalogVersion")
            }
            val catalog = hubdleSettings.catalog
            for ((alias, version) in catalog.replaceableVersions.get().entries) {
                builder.version(alias, version)
            }
            for ((alias, version) in catalog.replaceableStrictVersions.get().entries) {
                builder.version(alias) { it.strictly(version) }
            }
        }
    }

    private fun Settings.configureDokkaAggregation() {
        val projectPaths: List<String> =
            rootProject
                .descendants()
                .filter { descriptor: ProjectDescriptor -> descriptor.buildFile.exists() }
                .map(ProjectDescriptor::getPath)
        gradle.lifecycle.beforeProject { project: Project ->
            project.configureDokkaAggregation(projectPaths)
        }
    }

    private fun ProjectDescriptor.descendants(): List<ProjectDescriptor> =
        children.flatMap { child: ProjectDescriptor ->
            listOf(child) + child.descendants()
        }
}

@DslMarker public annotation class HubdleSettingsDslMarker

internal val Settings.hubdleSettings: HubdleSettingsExtension
    get() = checkNotNull(extensions.findByType())

private fun Settings.useHubdleOnAllProjects() {
    val useOnAllProjects: Boolean = hubdleSettings.useOnAllProjects.get()
    settings.gradle.lifecycle.beforeProject { project: Project ->
        if (useOnAllProjects) {
            project.pluginManager.apply(PluginId.JavierscHubdle.id)
        }
    }
}

/**
 * The Gradle property with the path of a `hubdle` version catalog TOML file, used instead of the
 * published `com.javiersc.hubdle:hubdle-version-catalog` artifact. Hubdle's functional tests set it
 * to the catalog of the repository, so they test it and don't download the published one, whose
 * dynamic `latest.release` version is looked up in every repository, Maven Central included.
 */
internal const val HubdleCatalogFileProperty: String = "hubdle.catalog.file"

private fun Settings.configureRepositories() {
    val googleMavenCentralMirror: GoogleMavenCentralMirror? = googleMavenCentralMirror()
    dependencyResolutionManagement { management ->
        management.repositories { repository ->
            repository.google { google ->
                google.mavenContent { content ->
                    content.includeGroupByRegex("androidx.*")
                    content.includeGroupByRegex("com\\.android.*")
                    content.includeGroupByRegex("com\\.google.*")
                }
            }
            if (googleMavenCentralMirror != null) {
                repository.googleMavenCentral(googleMavenCentralMirror)
            }
            repository.mavenCentral()
            repository.gradlePluginPortal()
        }
    }
    addRepositoriesBasedOnProperties()
}

/**
 * Applies the Kotlin Compiler Plugin DevKit settings plugin
 * (`org.jetbrains.kotlin.compiler.plugin.devkit`) if the Gradle property
 * `hubdle.kotlin.compiler.plugin.devkit` is `true`. The `compilerLibrary` and `compilerPlugin`
 * Kotlin projects need it.
 *
 * It is a Gradle property, as the `hubdle.repositories.*` ones, and not a `hubdleSettings` option,
 * because the DevKit settings plugin must be applied before the settings are evaluated: it adds its
 * repositories in `settingsEvaluated`.
 */
private fun Settings.configureCompilerPluginDevKit() {
    val isEnabled: Boolean = getBooleanProperty(DevKitProperty).getOrElse(false)
    if (isEnabled) pluginManager.apply(PluginId.JetbrainsKotlinCompilerPluginDevKit.id)
}

private fun Settings.configureHubdleCatalogTask() {
    gradle.rootProject { project ->
        project.pluginManager.apply(BasePlugin::class)

        val generateHubdleCatalogTask: TaskProvider<GenerateHubdleCatalogTask> =
            project.tasks.register<GenerateHubdleCatalogTask>("generateHubdleCatalog")

        val hubdleAliasToLibraries: Provider<Map<String, String>> = project.provider {
            project.hubdleCatalog?.libraryAliases.orEmpty().associateWith { alias ->
                val library: MinimalExternalModuleDependency? = project.library(alias).orNull
                val module: ModuleIdentifier? = library?.module
                val version: String? = library?.version
                when {
                    module != null && version != null -> "$module:$version"
                    module != null && version == null -> "$module"
                    else -> ""
                }
            }
        }

        generateHubdleCatalogTask.configure { task -> task.libraries.set(hubdleAliasToLibraries) }

        project.tasks.named(ASSEMBLE_TASK_NAME).configure { task ->
            task.dependsOn(generateHubdleCatalogTask)
        }
    }
}

private fun Settings.configureAutoInclude() {
    val autoInclude = hubdleSettings.autoInclude

    if (autoInclude.isEnabled.get()) {
        autoInclude.includes(*extractedProjects().toTypedArray())
        autoInclude.includedBuilds(*extractedBuildProjects().toTypedArray())

        for (include in autoInclude.includableProjects) {
            include(include)
        }

        for (includeBuild in autoInclude.includableBuilds) {
            includeBuild(includeBuild)
        }
    }
}

private fun Settings.configureGradleDevelocity() {
    pluginManager.apply("com.gradle.develocity")

    val isEnabled = hubdleSettings.buildScan.isEnabled
    val publishAlways = hubdleSettings.buildScan.publishAlways
    configure<DevelocityConfiguration> {
        buildScan { scan ->
            scan.publishing.onlyIf { isEnabled.get() && publishAlways.get() }
            scan.termsOfUseUrl.set("https://gradle.com/terms-of-service")
            scan.termsOfUseAgree.set("yes")
        }
    }
}

private fun Settings.configureAutoIncludeVersionCatalogs(objects: ObjectFactory) {
    dependencyResolutionManagement { management ->
        management.versionCatalogs { container ->
            val catalogs: Map<String, File> = tomlFileInGradleDirs.getCatalogs()
            for ((name, file) in catalogs) {
                container.create(name) { catalog ->
                    catalog.from(objects.fileCollection().from(file.absolutePath))
                }
            }
        }
    }
}

private val Settings.tomlFileInGradleDirs: Set<File>
    get() =
        (rootDir.resolve("gradle").listFiles().orEmpty().toSet() +
                settingsDir.resolve("gradle").listFiles().orEmpty().toSet())
            .filter { it.extension == "toml" }
            .toSet()

private fun Set<File>.getCatalogs(): Map<String, File> = mapNotNull { file ->
    if (file.isCatalog) file else null
}
    .mapNotNull { catalog ->
        val catalogName =
            when {
                catalog.name.contains("-libs") -> catalog.name.substringBefore("-")
                catalog.name.contains(".libs") -> catalog.name.substringBefore(".")
                else -> null
            }
        when {
            catalog.name == "libs.versions.catalog" -> null
            catalogName?.isNotBlank() == true -> "${catalogName}Libs" to catalog
            else -> null
        }
    }
    .toMap()

private val File.isCatalog: Boolean
    get() = name.endsWith("libs.versions.toml")

private fun Settings.googleMavenCentralMirror(): GoogleMavenCentralMirror? {
    val isEnabled: Boolean =
        getBooleanProperty("hubdle.repositories.google.mavenCentral").getOrElse(true)
    if (!isEnabled) return null
    val region: String =
        getStringProperty("hubdle.repositories.google.mavenCentral.region")
            .getOrElse(googleMavenCentralRegionByTimeZone())
            .lowercase()
    return when (region) {
        "us" -> GoogleMavenCentralMirror.US
        "eu" -> GoogleMavenCentralMirror.EU
        "asia" -> GoogleMavenCentralMirror.Asia
        else ->
            GoogleMavenCentralMirror.Other(
                "https://maven-central-$region.storage-download.googleapis.com/maven2"
            )
    }
}

private fun googleMavenCentralRegionByTimeZone(): String {
    val zone: String = ZoneId.systemDefault().id
    return when {
        zone.startsWith("Europe/") || zone.startsWith("Africa/") -> "eu"
        zone.startsWith("Asia/") || zone.startsWith("Australia/") || zone.startsWith("Indian/") ->
            "asia"
        else -> "us"
    }
}

private fun Settings.addRepositoriesBasedOnProperties() {
    fun getPropOrFalse(prop: String): Boolean =
        getBooleanProperty("hubdle.repositories.$prop").getOrElse(false)

    val shouldUseComposeDeb: Boolean = getPropOrFalse("jetbrains.compose.dev")
    val shouldUseKotlinBootstrap: Boolean = getPropOrFalse("jetbrains.kotlin.bootstrap")
    val shouldUseKotlinDev: Boolean = getPropOrFalse("jetbrains.kotlin.dev")
    val shouldUseSonatypeSnapshot: Boolean = getPropOrFalse("sonatype.snapshots")
    val shouldUseMavenLocal: Boolean = getPropOrFalse("mavenLocal")

    fun RepositoryHandler.configure() {
        if (shouldUseComposeDeb) maven(url = JetBrainsComposeDevRepo)
        if (shouldUseKotlinBootstrap) maven(url = JetBrainsKotlinBootstrapRepo)
        if (shouldUseKotlinDev) maven(url = JetBrainsKotlinDevRepo)
        if (shouldUseSonatypeSnapshot) maven(url = SonatypeSnapshotsRepo)
        if (shouldUseMavenLocal) mavenLocal()
    }

    pluginManagement.repositories(RepositoryHandler::configure)
    dependencyResolutionManagement.repositories(RepositoryHandler::configure)
}

private fun Settings.configureCoverage() {
    gradle.settingsEvaluated { settings: Settings ->
        if (settings.hubdleSettings.coverage.isEnabled.get()) {
            settings.the<KoverSettingsExtension>().enableCoverage()
            settings.gradle.lifecycle.beforeProject { project: Project ->
                if (project.path == project.isolated.rootProject.path) {
                    project.configureCoverageReports()
                }
                project.dependKoverArtifactOnAndroidCompilations()
            }
        }
    }
}

/**
 * TEMPORARY, remove it once Kover fixes https://github.com/Kotlin/kotlinx-kover/issues/826: the
 * `koverGenerateArtifact` task of the Kover aggregation plugin reads the classes of the Android
 * compile tasks without depending on them, which Gradle 9 rejects with AGP's built-in Kotlin ("uses
 * this output of task ':app:compileReleaseKotlin' without declaring an explicit or implicit
 * dependency").
 */
private fun Project.dependKoverArtifactOnAndroidCompilations() {
    for (android: PluginId in listOf(PluginId.AndroidApplication, PluginId.AndroidLibrary)) {
        pluginManager.withPlugin(android.id) {
            val compilations: TaskCollection<Task> = tasks.named { name: String ->
                name.startsWith("compile") &&
                    (name.endsWith("Kotlin") || name.endsWith("JavaWithJavac")) &&
                    "Test" !in name
            }
            tasks
                .named { name: String -> name == KoverAggregation.GenerateArtifactTaskName }
                .configureEach { task: Task -> task.dependsOn(compilations) }
        }
    }
}

private fun Project.configureCoverageReports() {
    tasks
        .named { name: String -> name == TestsTask.NAME }
        .configureEach { task: Task ->
            task.dependsOn(KoverAggregation.HtmlReportTaskName, KoverAggregation.XmlReportTaskName)
        }
}
