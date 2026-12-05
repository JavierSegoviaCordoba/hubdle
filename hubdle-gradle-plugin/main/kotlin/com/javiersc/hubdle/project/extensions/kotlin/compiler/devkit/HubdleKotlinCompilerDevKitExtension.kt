package com.javiersc.hubdle.project.extensions.kotlin.compiler.devkit

import com.javiersc.hubdle.project.extensions.HubdleDslMarker
import com.javiersc.hubdle.project.extensions._internal.ApplicablePlugin.Scope
import com.javiersc.hubdle.project.extensions.apis.HubdleEnableableExtension
import com.javiersc.hubdle.project.extensions.config.publishing.maven.configurableMavenPublishing
import com.javiersc.hubdle.project.extensions.kotlin.compiler.devkit._internal.checkDevKitSettingsPlugin
import com.javiersc.hubdle.project.extensions.kotlin.compiler.devkit._internal.configurableDevKitSrcDirs
import com.javiersc.hubdle.project.extensions.kotlin.compiler.devkit._internal.configureOptions
import com.javiersc.hubdle.project.extensions.kotlin.compiler.devkit._internal.devKitTestDataDirs
import com.javiersc.hubdle.project.extensions.kotlin.hubdleKotlin
import com.javiersc.hubdle.project.extensions.kotlin.shared.HubdleKotlinMinimalSourceSetConfigurableExtension
import com.javiersc.hubdle.project.extensions.shared.PluginId
import com.vanniktech.maven.publish.JavadocJar
import com.vanniktech.maven.publish.KotlinMultiplatform
import com.vanniktech.maven.publish.SourcesJar
import org.gradle.api.Action
import org.gradle.api.Project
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
    HubdleKotlinMinimalSourceSetConfigurableExtension(project),
    HubdleKotlinCompilerDevKitOptions<DevKitCompilerConfigExtension> {

    override val isEnabled: Property<Boolean> = property { false }

    override val requiredExtensions: Set<HubdleEnableableExtension>
        get() = setOf(hubdleKotlin)

    override val targetName: String = "common"

    internal abstract val devKitPluginId: PluginId

    override val cliMinVersion: Property<String> = propertyOptional()

    override val cliMaxVersion: Property<String> = propertyOptional()

    override val cliBetaAndRc: Property<BetaAndRc> = propertyOptional()

    override val testAgainst: SetProperty<String> = setProperty { emptySet() }

    override val useLatestDev: Property<Boolean> = property { false }

    override val useLatestBootstrap: Property<Boolean> = property { false }

    override val defaultTestVersion: Property<String> = propertyOptional()

    override val companionLibraries: SetProperty<String> = setProperty { emptySet() }

    override val pluginId: Property<String> = propertyOptional()

    override val generatedClassesPackage: Property<String> = propertyOptional()

    /** The lowest IDE build, for example `263` for IntelliJ IDEA 2026.3. */
    public val ideaMinVersion: Property<String> = propertyOptional()

    /** The highest IDE major build, for example `263`, unbounded if absent. */
    public val ideaMaxVersion: Property<Int> = propertyOptional()

    public val ideaIncludeRc: Property<Boolean> = propertyOptional()

    public val ideaIncludeEap: Property<Boolean> = propertyOptional()

    /**
     * Compiles and tests against the Kotlin compilers bundled in the IDEs from [min] to [max], so
     * an internal compiler API break that only shows up inside the IDE fails the build. Off by
     * default, as in the DevKit.
     */
    @HubdleDslMarker
    public fun ideaVersions(
        min: String,
        max: Int? = null,
        includeRc: Boolean = false,
        includeEap: Boolean = false,
    ) {
        ideaMinVersion.set(min)
        ideaMaxVersion.set(max)
        ideaIncludeRc.set(includeRc)
        ideaIncludeEap.set(includeEap)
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
     * `com.example.GenerateTestsKt`. The DevKit default is
     * `<generatedClassesPackage>.GenerateTestsKt`.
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

    @HubdleDslMarker
    override fun devKit(action: Action<DevKitCompilerConfigExtension>) {
        lazyConfigurable { action.execute(the()) }
    }

    @HubdleDslMarker
    public fun kotlin(action: Action<KotlinMultiplatformExtension>) {
        lazyConfigurable { action.execute(the()) }
    }

    override fun Project.defaultConfiguration() {
        beforeConfigurable { checkDevKitSettingsPlugin() }

        applicablePlugin(scope = Scope.CurrentProject, pluginId = devKitPluginId)

        configurableDevKitSrcDirs()

        configurableMavenPublishing {
            it.configure(
                KotlinMultiplatform(
                    javadocJar = JavadocJar.Empty(),
                    sourcesJar = SourcesJar.Sources(),
                )
            )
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
        devKit.configureOptions(project, this)
        generateTestsEnabled.orNull?.let { devKit.generateTestsEnabled.set(it) }
        generateTestsClass.orNull?.let { devKit.generateTestsClass.set(it) }

        val ideaMinVersion: String? = ideaMinVersion.orNull
        if (ideaMinVersion != null) {
            devKit.ideaVersions(
                min = ideaMinVersion,
                max = ideaMaxVersion.orNull,
                includeRc = ideaIncludeRc.getOrElse(false),
                includeEap = ideaIncludeEap.getOrElse(false),
            )
        } else {
            check(
                !ideaMaxVersion.isPresent && !ideaIncludeRc.isPresent && !ideaIncludeEap.isPresent
            ) {
                "`ideaMaxVersion`, `ideaIncludeRc` and `ideaIncludeEap` need `ideaMinVersion`, " +
                    "set them with `ideaVersions`"
            }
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

private val CompilerOptIns: List<String> =
    listOf(
        "org.jetbrains.kotlin.diagnostics.InternalDiagnosticFactoryMethod",
        "org.jetbrains.kotlin.ir.ObsoleteDescriptorBasedAPI",
        "org.jetbrains.kotlin.util.PrivateForInline",
        "org.jetbrains.kotlin.fir.resolve.dfa.DfaInternals",
        "org.jetbrains.kotlin.fir.resolve.transformers.AdapterForResolveProcessor",
        "org.jetbrains.kotlin.fir.symbols.SymbolInternals",
    )
