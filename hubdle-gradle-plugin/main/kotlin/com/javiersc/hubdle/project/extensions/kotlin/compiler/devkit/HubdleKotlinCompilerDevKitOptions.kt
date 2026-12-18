package com.javiersc.hubdle.project.extensions.kotlin.compiler.devkit

import com.javiersc.hubdle.project.extensions.HubdleDslMarker
import org.gradle.api.Action
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty
import org.jetbrains.kotlin.compiler.plugin.devkit.BetaAndRc
import org.jetbrains.kotlin.compiler.plugin.devkit.DevKitPropertiesDsl

/** The options shared by the extensions built with the Kotlin Compiler Plugin DevKit. */
public interface HubdleKotlinCompilerDevKitOptions<T : DevKitPropertiesDsl<*>> {

    /** The lowest Kotlin CLI version to compile and test against. */
    public val cliMinVersion: Property<String>

    /** The highest Kotlin CLI version to compile and test against, unbounded if absent. */
    public val cliMaxVersion: Property<String>

    /** The Beta and RC versions of the CLI range. The default is [BetaAndRc.LATEST]. */
    public val cliBetaAndRc: Property<BetaAndRc>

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
    public val testAgainst: SetProperty<String>

    @HubdleDslMarker
    public fun testAgainst(vararg versions: String) {
        testAgainst.addAll(*versions)
    }

    /** Tests against the latest Kotlin dev version, to react early to breaking changes. */
    public val useLatestDev: Property<Boolean>

    @HubdleDslMarker
    public fun useLatestDev(value: Boolean = true) {
        useLatestDev.set(value)
    }

    /**
     * The number of latest Kotlin bootstrap versions to test against, all builds of the newest base
     * version, to react early to breaking changes. `0`, the default, tests against none.
     */
    public val useLatestBootstrap: Property<Int>

    @HubdleDslMarker
    public fun useLatestBootstrap(count: Int = 1) {
        useLatestBootstrap.set(count)
    }

    /**
     * The Kotlin version of the `defaultTest` and `defaultFunctionalTest` tasks. The DevKit default
     * is the Kotlin Gradle Plugin version of the build.
     */
    public val defaultTestVersion: Property<String>

    @HubdleDslMarker
    public fun defaultTestVersion(value: String) {
        defaultTestVersion.set(value)
    }

    /**
     * Libraries that the test data can use, and that the Gradle plugin adds to the users' projects:
     * a project path (`:annotations`), the artifact of a project with the same group and version
     * (`annotations`), or the coordinates (`com.example:annotations:1.0.0`).
     */
    public val companionLibraries: SetProperty<String>

    @HubdleDslMarker
    public fun companionLibrary(value: String) {
        companionLibraries.add(value)
    }

    @HubdleDslMarker
    public fun companionLibrary(project: ProjectDependency) {
        companionLibraries.add(project.path)
    }

    /**
     * The plugin ID. The DevKit default is the group, and it is the default of
     * `generatedClassesPackage` and the class loader ID.
     */
    public val pluginId: Property<String>

    @HubdleDslMarker
    public fun pluginId(value: String) {
        pluginId.set(value)
    }

    /** The package of the generated classes, `pluginId` by default. */
    public val generatedClassesPackage: Property<String>

    @HubdleDslMarker
    public fun generatedClassesPackage(value: String) {
        generatedClassesPackage.set(value)
    }

    /** Configures the DevKit extension (`pluginDevKit { }`) directly. */
    @HubdleDslMarker public fun devKit(action: Action<T>)
}
