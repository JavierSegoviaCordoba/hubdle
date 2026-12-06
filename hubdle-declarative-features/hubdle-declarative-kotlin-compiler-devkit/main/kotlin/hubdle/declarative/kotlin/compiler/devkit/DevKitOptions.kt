package hubdle.declarative.kotlin.compiler.devkit

import hubdle.declarative.kotlin.compiler.devkit.dsl.HubdleKotlinCompilerCliVersions
import hubdle.declarative.kotlin.compiler.devkit.dsl.HubdleKotlinCompilerIdeaVersions
import hubdle.declarative.kotlin.compiler.devkit.dsl.HubdleKotlinCompilerLibrary
import hubdle.declarative.kotlin.compiler.devkit.dsl.HubdleKotlinCompilerPlugin
import hubdle.declarative.kotlin.compiler.devkit.dsl.HubdleKotlinCompilerSourceSet
import hubdle.declarative.kotlin.compiler.devkit.dsl.HubdleKotlinCompilerVersionHierarchy
import org.gradle.api.provider.Provider

internal class DevKitOptions(
    val cliVersions: Provider<HubdleKotlinCompilerCliVersions>,
    val ideaVersions: Provider<HubdleKotlinCompilerIdeaVersions>,
    val testAgainst: Provider<List<String>>,
    val useLatestDev: Provider<Boolean>,
    val useLatestBootstrap: Provider<Boolean>,
    val defaultTestVersion: Provider<String>,
    val companionLibraries: Provider<List<String>>,
    val pluginId: Provider<String>,
    val generatedClassesPackage: Provider<String>,
    val generateTests: Provider<Boolean>,
    val generateTestsClass: Provider<String>,
    val versionHierarchy: Provider<HubdleKotlinCompilerVersionHierarchy>,
    val main: Provider<HubdleKotlinCompilerSourceSet>,
    val test: Provider<HubdleKotlinCompilerSourceSet>,
)

internal fun HubdleKotlinCompilerLibrary.toDevKitOptions(): DevKitOptions =
    DevKitOptions(
        cliVersions = cliVersions(),
        ideaVersions = ideaVersions(),
        testAgainst = testAgainst(),
        useLatestDev = useLatestDev(),
        useLatestBootstrap = useLatestBootstrap(),
        defaultTestVersion = defaultTestVersion(),
        companionLibraries = companionLibraries(),
        pluginId = pluginId(),
        generatedClassesPackage = generatedClassesPackage(),
        generateTests = generateTests(),
        generateTestsClass = generateTestsClass(),
        versionHierarchy = versionHierarchy(),
        main = main(),
        test = test(),
    )

internal fun HubdleKotlinCompilerPlugin.toDevKitOptions(): DevKitOptions =
    DevKitOptions(
        cliVersions = cliVersions(),
        ideaVersions = ideaVersions(),
        testAgainst = testAgainst(),
        useLatestDev = useLatestDev(),
        useLatestBootstrap = useLatestBootstrap(),
        defaultTestVersion = defaultTestVersion(),
        companionLibraries = companionLibraries(),
        pluginId = pluginId(),
        generatedClassesPackage = generatedClassesPackage(),
        generateTests = generateTests(),
        generateTestsClass = generateTestsClass(),
        versionHierarchy = versionHierarchy(),
        main = main(),
        test = test(),
    )
