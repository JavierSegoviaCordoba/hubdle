package com.javiersc.hubdle.project.extensions.kotlin.compiler.devkit._internal

import org.gradle.api.Project
import org.jetbrains.kotlin.compiler.plugin.devkit.BetaAndRc
import org.jetbrains.kotlin.compiler.plugin.devkit.DevKitPropertiesDsl

/** The Hubdle DSL options of the DevKit Gradle properties that select the Kotlin versions. */
internal class DevKitVersions(
    val cliMinVersion: String?,
    val cliMaxVersion: String?,
    val cliBetaAndRc: BetaAndRc,
    val testAgainst: Set<String>,
    val useLatestDev: Boolean,
    val useLatestBootstrap: Boolean,
    val defaultTestVersion: String?,
    val companionLibraries: Set<String>,
)

internal fun DevKitPropertiesDsl<*>.configureVersions(project: Project, versions: DevKitVersions) {
    if (versions.cliMinVersion != null) {
        cliVersions(versions.cliMinVersion, versions.cliMaxVersion, versions.cliBetaAndRc)
    }
    for (version in versions.testAgainst) testAgainst(version)
    if (versions.useLatestDev) useLatestDev()
    if (versions.useLatestBootstrap) useLatestBootstrap()
    if (versions.defaultTestVersion != null) defaultTestVersion(versions.defaultTestVersion)
    for (library in versions.companionLibraries) {
        if (library.startsWith(":")) companionLibrary(project.project(library))
        else companionLibrary(library)
    }
}
