package com.javiersc.hubdle.project.extensions.kotlin.compiler.devkit._internal

import com.javiersc.gradle.properties.extensions.getBooleanProperty
import com.javiersc.hubdle.project.extensions.kotlin.compiler.devkit.HubdleKotlinCompilerDevKitOptions
import org.gradle.api.Project
import org.jetbrains.kotlin.compiler.plugin.devkit.BetaAndRc
import org.jetbrains.kotlin.compiler.plugin.devkit.DevKitPropertiesDsl

internal fun DevKitPropertiesDsl<*>.configureOptions(
    project: Project,
    options: HubdleKotlinCompilerDevKitOptions<*>,
) {
    options.pluginId.orNull?.let { id: String -> pluginId.set(id) }
    options.generatedClassesPackage.orNull?.let { packageName: String ->
        generatedClassesPackage.set(packageName)
    }

    val cliMinVersion: String? = options.cliMinVersion.orNull
    if (cliMinVersion != null) {
        cliVersions(
            cliMinVersion,
            options.cliMaxVersion.orNull,
            options.cliBetaAndRc.getOrElse(BetaAndRc.LATEST),
        )
    } else {
        check(!options.cliMaxVersion.isPresent && !options.cliBetaAndRc.isPresent) {
            "`cliMaxVersion` and `cliBetaAndRc` need `cliMinVersion`, set them with `cliVersions`"
        }
    }
    for (version in options.testAgainst.get()) testAgainst(version)
    if (options.useLatestDev.get()) useLatestDev()
    val latestBootstrapCount: Int = options.useLatestBootstrap.get()
    check(latestBootstrapCount >= 0) {
        "`useLatestBootstrap` needs a count of 0 or more, but it is $latestBootstrapCount"
    }
    if (latestBootstrapCount > 0) useLatestBootstrap(latestBootstrapCount)
    options.defaultTestVersion.orNull?.let(::defaultTestVersion)
    for (library in options.companionLibraries.get()) {
        if (library.startsWith(":")) companionLibrary(project.project(library))
        else companionLibrary(library)
    }
}

internal fun Project.checkDevKitSettingsPlugin() {
    check(getBooleanProperty(DevKitProperty).orElse(false).get()) {
        "The Kotlin Compiler Plugin DevKit needs its settings plugin. Add `$DevKitProperty=true` " +
            "to the `gradle.properties` file."
    }
}

internal const val DevKitProperty: String = "hubdle.kotlin.compiler.plugin.devkit"
