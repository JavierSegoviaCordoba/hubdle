package com.javiersc.hubdle.project.extensions._internal

import com.android.build.api.dsl.AndroidSourceDirectorySet
import com.android.build.api.dsl.AndroidSourceSet
import com.javiersc.hubdle.project.extensions.android._internal.findAndroidCommonExtension
import java.io.File
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.Project
import org.gradle.kotlin.dsl.findByType
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

/**
 * The Kotlin source sets, or `null` if the project has not got them.
 *
 * The Android application and library projects compile Kotlin with the Android Gradle plugin
 * built-in Kotlin, so their sources are in the [androidSourceSetsOrNull], and reading their Kotlin
 * source sets is an error (https://youtrack.jetbrains.com/issue/KT-74451).
 */
internal val Project.kotlinSourceSetsOrNull: NamedDomainObjectContainer<KotlinSourceSet>?
    get() =
        when (val kotlin: KotlinProjectExtension? = extensions.findByType()) {
            null,
            is KotlinAndroidProjectExtension -> null
            else -> kotlin.sourceSets
        }

/** The Android source sets of an Android application or library project, or `null`. */
internal val Project.androidSourceSetsOrNull: NamedDomainObjectContainer<out AndroidSourceSet>?
    get() = findAndroidCommonExtension()?.sourceSets

/** The directories of the Kotlin source sets, or the Android ones in Android projects. */
internal fun Project.sourceSetsDirs(
    kotlin: (KotlinSourceSet) -> Iterable<File>,
    android: (AndroidSourceSet) -> Iterable<AndroidSourceDirectorySet>,
): Set<File> {
    val kotlinDirs: List<File> = kotlinSourceSetsOrNull?.flatMap(kotlin).orEmpty()
    val androidDirs: List<File> =
        androidSourceSetsOrNull
            ?.flatMap(android)
            ?.flatMap(AndroidSourceDirectorySet::directories)
            ?.map(::file)
            .orEmpty()
    return (kotlinDirs + androidDirs).toSet()
}
