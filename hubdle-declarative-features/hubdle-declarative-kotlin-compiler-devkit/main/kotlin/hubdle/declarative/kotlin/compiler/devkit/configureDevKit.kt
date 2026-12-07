package hubdle.declarative.kotlin.compiler.devkit

import hubdle.declarative.kotlin.compiler.devkit.dsl.BetaAndRc
import hubdle.declarative.kotlin.compiler.devkit.dsl.HubdleKotlinCompilerCliVersions
import hubdle.declarative.kotlin.compiler.devkit.dsl.HubdleKotlinCompilerIdeaVersions
import hubdle.declarative.kotlin.compiler.devkit.dsl.HubdleKotlinCompilerVersionHierarchy
import hubdle.platform.KotlinSourceSetNames.CommonMain
import hubdle.platform.KotlinSourceSetNames.CommonTest
import hubdle.platform.configureDependencies
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.provider.Provider
import org.jetbrains.kotlin.compiler.plugin.devkit.BetaAndRc as DevKitBetaAndRc
import org.jetbrains.kotlin.compiler.plugin.devkit.DevKitCompilerConfigExtension
import org.jetbrains.kotlin.compiler.plugin.devkit.DevKitHierarchyBuilder
import org.jetbrains.kotlin.compiler.plugin.devkit.DevKitPropertiesDsl
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet
import org.jetbrains.kotlin.gradle.plugin.LanguageSettingsBuilder

internal fun Project.configureDevKit(
    pluginId: String,
    options: DevKitOptions,
    log: (String) -> Unit,
): DevKitCompilerConfigExtension {
    checkDevKitSettingsPlugin()
    pluginManager.apply(pluginId)
    val kotlin: KotlinMultiplatformExtension =
        extensions.getByType(KotlinMultiplatformExtension::class.java)
    val devKit: DevKitCompilerConfigExtension =
        extensions.getByType(DevKitCompilerConfigExtension::class.java)
    configureDevKitSourceSets(kotlin, log)
    configureOptIns(kotlin)
    configureSourceSetDependencies(kotlin, options)
    devKit.configureOptions(this, options)
    DeleteCompilerTextTestFiles.register(this).configure { task: DeleteCompilerTextTestFiles ->
        task.testDataDirectories.from(devKitTestDataDirectories(kotlin))
    }
    afterEvaluate { evaluated: Project ->
        log(
            "Project '${evaluated.path}' uses the DevKit with " +
                "pluginId=${devKit.pluginId.get()}, " +
                "classLoaderId=${devKit.classLoaderId.get()}, " +
                "generatedClassesPackage=${devKit.generatedClassesPackage.get()}, " +
                "generateTests=${devKit.generateTestsEnabled.get()}"
        )
    }
    return devKit
}

internal fun Project.checkDevKitSettingsPlugin() {
    check(plugins.any(Plugin<*>::isDevKitSettingsPlugin)) {
        "The Kotlin Compiler Plugin DevKit needs its settings plugin. Add " +
            "`{ id \"$DEVKIT_SETTINGS_PLUGIN_ID\", version \"<version>\" }` to the `plugins` of " +
            "the `settings.gradle.xdl` file."
    }
}

private fun Plugin<*>.isDevKitSettingsPlugin(): Boolean =
    javaClass.name == DEVKIT_FUNCTIONAL_TEST_PUBLISHING_PLUGIN

private fun configureOptIns(kotlin: KotlinMultiplatformExtension) {
    kotlin.sourceSets.configureEach { sourceSet: KotlinSourceSet ->
        sourceSet.languageSettings { settings: LanguageSettingsBuilder ->
            for (optIn: String in COMPILER_OPT_INS) settings.optIn(optIn)
        }
    }
}

private fun configureSourceSetDependencies(
    kotlin: KotlinMultiplatformExtension,
    options: DevKitOptions,
) {
    kotlin.sourceSets.named(CommonMain).configure { sourceSet: KotlinSourceSet ->
        sourceSet.configureDependencies(options.main)
    }
    kotlin.sourceSets.named(CommonTest).configure { sourceSet: KotlinSourceSet ->
        sourceSet.configureDependencies(options.test)
    }
}

private fun DevKitCompilerConfigExtension.configureOptions(
    project: Project,
    options: DevKitOptions,
) {
    val generateTests: Boolean? = options.generateTests.orNull
    if (generateTests != null) generateTestsEnabled.set(generateTests)
    val generateTestsClass: String? = options.generateTestsClass.orNull
    if (generateTestsClass != null) this.generateTestsClass.set(generateTestsClass)
    configurePropertiesOptions(
        project = project,
        cliVersions = options.cliVersions,
        ideaVersions = options.ideaVersions,
        testAgainst = options.testAgainst,
        useLatestDev = options.useLatestDev,
        useLatestBootstrap = options.useLatestBootstrap,
        defaultTestVersion = options.defaultTestVersion,
        companionLibraries = options.companionLibraries,
        pluginId = options.pluginId,
        generatedClassesPackage = options.generatedClassesPackage,
    )
    val hierarchy: HubdleKotlinCompilerVersionHierarchy? = options.versionHierarchy.orNull
    if (hierarchy != null) {
        versionHierarchy { configure(hierarchy) }
    }
}

internal fun DevKitPropertiesDsl<*>.configurePropertiesOptions(
    project: Project,
    cliVersions: Provider<HubdleKotlinCompilerCliVersions>,
    ideaVersions: Provider<HubdleKotlinCompilerIdeaVersions>,
    testAgainst: Provider<List<String>>,
    useLatestDev: Provider<Boolean>,
    useLatestBootstrap: Provider<Boolean>,
    defaultTestVersion: Provider<String>,
    companionLibraries: Provider<List<String>>,
    pluginId: Provider<String>,
    generatedClassesPackage: Provider<String>,
) {
    val id: String? = pluginId.orNull
    if (id != null) this.pluginId.set(id)
    val classesPackage: String? = generatedClassesPackage.orNull
    if (classesPackage != null) this.generatedClassesPackage.set(classesPackage)
    val cli: HubdleKotlinCompilerCliVersions? = cliVersions.orNull
    if (cli != null) {
        cliVersions(
            min = cli.min().get(),
            max = cli.max().orNull,
            betaAndRc = cli.betaAndRc().get().toDevKitBetaAndRc(),
        )
    }
    val idea: HubdleKotlinCompilerIdeaVersions? = ideaVersions.orNull
    if (idea != null) {
        ideaVersions(
            min = idea.min().get(),
            max = idea.max().orNull,
            includeRc = idea.includeRc().get(),
            includeEap = idea.includeEap().get(),
        )
    }
    for (version: String in testAgainst.orNull.orEmpty()) testAgainst(version)
    if (useLatestDev.get()) useLatestDev()
    if (useLatestBootstrap.get()) useLatestBootstrap()
    val defaultVersion: String? = defaultTestVersion.orNull
    if (defaultVersion != null) defaultTestVersion(defaultVersion)
    for (library: String in companionLibraries.orNull.orEmpty()) {
        if (library.startsWith(":")) companionLibrary(project.project(library))
        else companionLibrary(library)
    }
}

private fun DevKitHierarchyBuilder.configure(hierarchy: HubdleKotlinCompilerVersionHierarchy) {
    for (version: String in hierarchy.pre().orNull.orEmpty()) pre(version)
    for (version: String in hierarchy.post().orNull.orEmpty()) post(version)
    for (version: String in hierarchy.split().orNull.orEmpty()) split(version)
    for (version: String in hierarchy.preDev().orNull.orEmpty()) preDev(version.toKotlinVersion())
    for (version: String in hierarchy.postDev().orNull.orEmpty()) {
        postDev(version.toKotlinVersion())
    }
    for (version: String in hierarchy.splitDev().orNull.orEmpty()) {
        splitDev(version.toKotlinVersion())
    }
    for (version: String in hierarchy.splitDevCli().orNull.orEmpty()) {
        splitDevCli(version.toKotlinVersion())
    }
}

private fun String.toKotlinVersion(): KotlinVersion {
    val parts: List<Int> = split('.').map(String::toInt)
    return KotlinVersion(parts[0], parts[1], parts.getOrElse(2) { 0 })
}

private fun BetaAndRc.toDevKitBetaAndRc(): DevKitBetaAndRc =
    when (this) {
        BetaAndRc.latest -> DevKitBetaAndRc.LATEST
        BetaAndRc.none -> DevKitBetaAndRc.NONE
        BetaAndRc.all -> DevKitBetaAndRc.ALL
    }

private const val DEVKIT_SETTINGS_PLUGIN_ID: String = "org.jetbrains.kotlin.compiler.plugin.devkit"

private const val DEVKIT_FUNCTIONAL_TEST_PUBLISHING_PLUGIN: String =
    "org.jetbrains.kotlin.compiler.plugin.devkit.DevKitFunctionalTestPublishingPlugin"

private val COMPILER_OPT_INS: List<String> =
    listOf(
        "org.jetbrains.kotlin.diagnostics.InternalDiagnosticFactoryMethod",
        "org.jetbrains.kotlin.ir.ObsoleteDescriptorBasedAPI",
        "org.jetbrains.kotlin.util.PrivateForInline",
        "org.jetbrains.kotlin.fir.resolve.dfa.DfaInternals",
        "org.jetbrains.kotlin.fir.resolve.transformers.AdapterForResolveProcessor",
        "org.jetbrains.kotlin.fir.symbols.SymbolInternals",
    )
