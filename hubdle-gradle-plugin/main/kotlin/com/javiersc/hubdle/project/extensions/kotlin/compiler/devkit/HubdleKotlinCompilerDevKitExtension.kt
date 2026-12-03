package com.javiersc.hubdle.project.extensions.kotlin.compiler.devkit

import com.javiersc.hubdle.project.extensions.HubdleDslMarker
import com.javiersc.hubdle.project.extensions._internal.ApplicablePlugin.Scope
import com.javiersc.hubdle.project.extensions.apis.HubdleEnableableExtension
import com.javiersc.hubdle.project.extensions.config.publishing.maven.configurableMavenPublishing
import com.javiersc.hubdle.project.extensions.kotlin.compiler.devkit._internal.DevKitVersions
import com.javiersc.hubdle.project.extensions.kotlin.compiler.devkit._internal.configurableDevKitSrcDirs
import com.javiersc.hubdle.project.extensions.kotlin.compiler.devkit._internal.configureVersions
import com.javiersc.hubdle.project.extensions.kotlin.compiler.devkit._internal.devKitTestDataDirs
import com.javiersc.hubdle.project.extensions.kotlin.hubdleKotlin
import com.javiersc.hubdle.project.extensions.kotlin.shared.HubdleKotlinMinimalSourceSetConfigurableExtension
import com.javiersc.hubdle.project.extensions.shared.PluginId
import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.KotlinMultiplatform
import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty
import org.gradle.kotlin.dsl.register
import org.jetbrains.kotlin.compiler.plugin.devkit.BetaAndRc
import org.jetbrains.kotlin.compiler.plugin.devkit.DevKitCompilerConfigExtension
import org.jetbrains.kotlin.compiler.plugin.devkit.DevKitHierarchyBuilder
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension

/**
 * Base of the projects built with the
 * [Kotlin Compiler Plugin DevKit](https://github.com/Kotlin/compiler-plugin-dev-kit).
 *
 * The DevKit applies the Kotlin `multiplatform` plugin and registers one target per Kotlin compiler
 * version, so Hubdle adds no regular target (`jvm()`, `js()`…). The settings must apply the DevKit
 * settings plugin, with the Gradle property `hubdle.kotlin.compiler.plugin.devkit=true`.
 */
public abstract class HubdleKotlinCompilerDevKitExtension(project: Project) :
    HubdleKotlinMinimalSourceSetConfigurableExtension(project) {

    override val isEnabled: Property<Boolean> = property { false }

    override val requiredExtensions: Set<HubdleEnableableExtension>
        get() = setOf(hubdleKotlin)

    override val targetName: String = "common"

    internal abstract val devKitPluginId: PluginId

    /** The lowest Kotlin CLI version to compile and test against. */
    public val cliMinVersion: Property<String> = propertyOptional()

    /** The highest Kotlin CLI version to compile and test against, unbounded if absent. */
    public val cliMaxVersion: Property<String> = propertyOptional()

    /** The Beta and RC versions of the CLI range. The default is [BetaAndRc.LATEST]. */
    public val cliBetaAndRc: Property<BetaAndRc> = property { BetaAndRc.LATEST }

    /**
     * Adds every stable Kotlin version from [min] to [max] (unbounded if `null`), and the Beta and
     * RC versions that [betaAndRc] selects: [BetaAndRc.LATEST] adds the ones of the newest version,
     * the release in preparation, [BetaAndRc.NONE] none, and [BetaAndRc.ALL] all of them.
     *
     * The DevKit always adds the Kotlin Gradle Plugin version of the build too: it is the first
     * version it registers, when it is applied.
     */
    @HubdleDslMarker
    public fun cliVersions(
        min: String,
        max: String? = null,
        betaAndRc: BetaAndRc = BetaAndRc.LATEST,
    ) {
        cliMinVersion.set(min)
        cliMaxVersion.set(max)
        cliBetaAndRc.set(betaAndRc)
    }

    /** Other Kotlin versions to test against, for example `2.4.0-dev-1234`. */
    public val testAgainst: SetProperty<String> = setProperty { emptySet() }

    @HubdleDslMarker
    public fun testAgainst(vararg versions: String) {
        testAgainst.addAll(*versions)
    }

    /** Tests against the latest Kotlin dev version, to react early to breaking changes. */
    public val useLatestDev: Property<Boolean> = property { false }

    @HubdleDslMarker
    public fun useLatestDev(value: Boolean = true) {
        useLatestDev.set(value)
    }

    /** Tests against the latest Kotlin bootstrap version, to react early to breaking changes. */
    public val useLatestBootstrap: Property<Boolean> = property { false }

    @HubdleDslMarker
    public fun useLatestBootstrap(value: Boolean = true) {
        useLatestBootstrap.set(value)
    }

    /**
     * The Kotlin version of the `defaultTest` task. The DevKit default is the Kotlin Gradle Plugin
     * version of the build.
     */
    public val defaultTestVersion: Property<String> = propertyOptional()

    @HubdleDslMarker
    public fun defaultTestVersion(value: String) {
        defaultTestVersion.set(value)
    }

    /**
     * Libraries that the test data can use, and that the Gradle plugin adds to the users' projects:
     * a project path (`:annotations`), the artifact of a project with the same group and version
     * (`annotations`), or the coordinates (`com.example:annotations:1.0.0`).
     */
    public val companionLibraries: SetProperty<String> = setProperty { emptySet() }

    @HubdleDslMarker
    public fun companionLibrary(value: String) {
        companionLibraries.add(value)
    }

    @HubdleDslMarker
    public fun companionLibrary(project: ProjectDependency) {
        companionLibraries.add(project.path)
    }

    private val versions: DevKitVersions
        get() =
            DevKitVersions(
                cliMinVersion = cliMinVersion.orNull,
                cliMaxVersion = cliMaxVersion.orNull,
                cliBetaAndRc = cliBetaAndRc.get(),
                testAgainst = testAgainst.get(),
                useLatestDev = useLatestDev.get(),
                useLatestBootstrap = useLatestBootstrap.get(),
                defaultTestVersion = defaultTestVersion.orNull,
                companionLibraries = companionLibraries.get(),
            )

    /**
     * Compile and test against the Kotlin compilers bundled in the IDEs of the IDE range. Enabled
     * by default: without an IDE range, an internal compiler API break only shows up inside the
     * IDE.
     */
    public val ideaVersionsEnabled: Property<Boolean> = property { true }

    @HubdleDslMarker
    public fun ideaVersionsEnabled(value: Boolean) {
        ideaVersionsEnabled.set(value)
    }

    /** The lowest IDE build, for example `263` for IntelliJ IDEA 2026.3. */
    public val ideaMinVersion: Property<String> = property { DefaultIdeaMinVersion }

    /** The highest IDE major build, for example `263`, unbounded if absent. */
    public val ideaMaxVersion: Property<Int> = propertyOptional()

    public val ideaIncludeRc: Property<Boolean> = property { true }

    public val ideaIncludeEap: Property<Boolean> = property { true }

    /** Sets the IDE range. The default is IntelliJ IDEA 2026.3+, RC and EAP included. */
    @HubdleDslMarker
    public fun ideaVersions(
        min: String,
        max: Int? = null,
        includeRc: Boolean = true,
        includeEap: Boolean = true,
    ) {
        ideaMinVersion.set(min)
        ideaMaxVersion.set(max)
        ideaIncludeRc.set(includeRc)
        ideaIncludeEap.set(includeEap)
    }

    /** The plugin ID and the package of the generated classes. The DevKit default is the group. */
    public val pluginPackage: Property<String> = propertyOptional()

    @HubdleDslMarker
    public fun pluginPackage(value: String) {
        pluginPackage.set(value)
    }

    /**
     * Generates and runs the compiler tests. The DevKit default is `true` for `compilerPlugin` and
     * `false` for `compilerLibrary`.
     */
    public val generateTestsEnabled: Property<Boolean> = propertyOptional()

    @HubdleDslMarker
    public fun generateTests(value: Boolean = true) {
        generateTestsEnabled.set(value)
    }

    /**
     * The class with the `main` function that generates the tests, for example
     * `com.example.GenerateTestsKt`. The DevKit default is `<pluginPackage>.GenerateTestsKt`.
     */
    public val generateTestsClass: Property<String> = propertyOptional()

    @HubdleDslMarker
    public fun generateTestsClass(value: String) {
        generateTestsClass.set(value)
    }

    /**
     * Groups the Kotlin versions in source sets, for code that differs between versions. For
     * example, `splitDev(2, 5)` creates `pre25Dev/main/kotlin` and `post25Dev/main/kotlin`.
     */
    @HubdleDslMarker
    public fun versionHierarchy(action: Action<DevKitHierarchyBuilder>) {
        lazyConfigurable {
            the<DevKitCompilerConfigExtension>().versionHierarchy { action.execute(this) }
        }
    }

    /** Configures the DevKit extension (`pluginDevKit { }`) directly. */
    @HubdleDslMarker
    public fun devKit(action: Action<DevKitCompilerConfigExtension>) {
        lazyConfigurable { action.execute(the()) }
    }

    @HubdleDslMarker
    public fun kotlin(action: Action<KotlinMultiplatformExtension>) {
        lazyConfigurable { action.execute(the()) }
    }

    override fun Project.defaultConfiguration() {
        applicablePlugin(scope = Scope.CurrentProject, pluginId = devKitPluginId)

        configurableDevKitSrcDirs()

        configurableMavenPublishing {
            it.configure(KotlinMultiplatform(javadocJar = JavadocJar.Empty(), sourcesJar = true))
        }

        lazyConfigurable {
            configureOptIns()
            configureDevKit(the())

            tasks
                .register<DeleteCompilerTextTestFiles>(DeleteCompilerTextTestFiles.NAME)
                .configure { task ->
                    task.testDataDirectories.from(devKitTestDataDirs())
                }
        }
    }

    internal open fun configureDevKit(devKit: DevKitCompilerConfigExtension) {
        pluginPackage.orNull?.let { devKit.pluginPackage.set(it) }

        devKit.configureVersions(project, versions)
        generateTestsEnabled.orNull?.let { devKit.generateTestsEnabled.set(it) }
        generateTestsClass.orNull?.let { devKit.generateTestsClass.set(it) }

        if (ideaVersionsEnabled.get()) {
            devKit.ideaVersions(
                min = ideaMinVersion.get(),
                max = ideaMaxVersion.orNull,
                includeRc = ideaIncludeRc.get(),
                includeEap = ideaIncludeEap.get(),
            )
        }
    }

    /** The DevKit already adds `ExperimentalCompilerApi` and `UnsafeDuringIrConstructionAPI`. */
    private fun configureOptIns() {
        the<KotlinProjectExtension>().sourceSets.configureEach { sourceSet ->
            sourceSet.languageSettings { settings ->
                for (optIn in CompilerOptIns) settings.optIn(optIn)
            }
        }
    }
}

private const val DefaultIdeaMinVersion = "263"

private val CompilerOptIns: List<String> =
    listOf(
        "org.jetbrains.kotlin.diagnostics.InternalDiagnosticFactoryMethod",
        "org.jetbrains.kotlin.ir.ObsoleteDescriptorBasedAPI",
        "org.jetbrains.kotlin.util.PrivateForInline",
        "org.jetbrains.kotlin.fir.resolve.dfa.DfaInternals",
        "org.jetbrains.kotlin.fir.resolve.transformers.AdapterForResolveProcessor",
        "org.jetbrains.kotlin.fir.symbols.SymbolInternals",
    )
