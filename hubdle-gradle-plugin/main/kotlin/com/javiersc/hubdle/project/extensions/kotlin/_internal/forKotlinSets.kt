package com.javiersc.hubdle.project.extensions.kotlin._internal

import com.javiersc.hubdle.project.extensions._internal.androidSourceSetsOrNull
import com.javiersc.hubdle.project.extensions._internal.kotlinSourceSetsOrNull
import com.javiersc.hubdle.project.extensions.shared.HubdleSourceSetDependencies
import org.gradle.api.Project

/**
 * Adds dependencies to the source sets with the given [names]: the Kotlin source sets, or the
 * Android ones in the Android application and library projects, which compile Kotlin with the
 * Android Gradle plugin built-in Kotlin.
 */
internal fun Project.forKotlinSetsDependencies(
    vararg names: String,
    action: HubdleSourceSetDependencies.() -> Unit,
) {
    kotlinSourceSetsOrNull?.configureEach { set ->
        if (set.name in names) action(HubdleSourceSetDependencies(dependencies, set))
    }
    androidSourceSetsOrNull?.configureEach { set ->
        if (set.name in names) action(HubdleSourceSetDependencies(dependencies, set))
    }
}
