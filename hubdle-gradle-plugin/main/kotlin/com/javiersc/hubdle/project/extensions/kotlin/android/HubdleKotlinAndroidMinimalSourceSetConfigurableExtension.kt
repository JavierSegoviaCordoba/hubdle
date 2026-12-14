package com.javiersc.hubdle.project.extensions.kotlin.android

import com.android.build.api.dsl.AndroidSourceSet
import com.javiersc.hubdle.project.extensions.HubdleDslMarker
import com.javiersc.hubdle.project.extensions._internal.MAIN
import com.javiersc.hubdle.project.extensions._internal.TEST
import com.javiersc.hubdle.project.extensions.android._internal.androidCommonExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleMinimalSourceSetConfigurableExtension
import com.javiersc.hubdle.project.extensions.shared.HubdleSourceSetDependencies
import org.gradle.api.Action
import org.gradle.api.NamedDomainObjectProvider
import org.gradle.api.Project

/**
 * The Android application and library projects, whose source sets are the Android ones, as `main`,
 * `test` or `androidTest`.
 *
 * They compile Kotlin with the Android Gradle plugin built-in Kotlin, which doesn't allow Kotlin
 * source sets, so the dependencies of a source set are added with [dependencies]:
 * ```kotlin
 * main {
 *     dependencies {
 *         implementation(libs.foo)
 *     }
 * }
 * ```
 */
public abstract class HubdleKotlinAndroidMinimalSourceSetConfigurableExtension(project: Project) :
    HubdleMinimalSourceSetConfigurableExtension<AndroidSourceSet>(project) {

    override val main: NamedDomainObjectProvider<out AndroidSourceSet>
        get() = namedSourceSet(MAIN)

    override val test: NamedDomainObjectProvider<out AndroidSourceSet>
        get() = namedSourceSet(TEST)

    override fun namedSourceSet(name: String): NamedDomainObjectProvider<out AndroidSourceSet> =
        project.androidCommonExtension().sourceSets.named(name)

    @HubdleDslMarker
    public fun AndroidSourceSet.dependencies(action: Action<HubdleSourceSetDependencies>) {
        action.execute(HubdleSourceSetDependencies(project.dependencies, this))
    }
}
