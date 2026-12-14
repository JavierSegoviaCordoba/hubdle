package com.javiersc.hubdle.project.extensions.shared

import com.android.build.api.dsl.AndroidSourceSet
import org.gradle.api.artifacts.Dependency
import org.gradle.api.artifacts.dsl.DependencyHandler
import org.jetbrains.kotlin.gradle.plugin.HasKotlinDependencies

/**
 * The dependencies of a source set, as `implementation(libs.foo)`.
 *
 * Android projects use it in their source sets, as `main { dependencies { ... } }`, as the Android
 * Gradle plugin built-in Kotlin doesn't allow Kotlin source sets and their `dependencies { }`.
 */
public class HubdleSourceSetDependencies
internal constructor(
    private val dependencies: DependencyHandler,
    private val apiConfigurationName: String,
    private val implementationConfigurationName: String,
    private val compileOnlyConfigurationName: String,
    private val runtimeOnlyConfigurationName: String,
) {

    internal constructor(
        dependencies: DependencyHandler,
        sourceSet: AndroidSourceSet,
    ) : this(
        dependencies = dependencies,
        apiConfigurationName = sourceSet.apiConfigurationName,
        implementationConfigurationName = sourceSet.implementationConfigurationName,
        compileOnlyConfigurationName = sourceSet.compileOnlyConfigurationName,
        runtimeOnlyConfigurationName = sourceSet.runtimeOnlyConfigurationName,
    )

    internal constructor(
        dependencies: DependencyHandler,
        sourceSet: HasKotlinDependencies,
    ) : this(
        dependencies = dependencies,
        apiConfigurationName = sourceSet.apiConfigurationName,
        implementationConfigurationName = sourceSet.implementationConfigurationName,
        compileOnlyConfigurationName = sourceSet.compileOnlyConfigurationName,
        runtimeOnlyConfigurationName = sourceSet.runtimeOnlyConfigurationName,
    )

    public fun api(dependencyNotation: Any): Dependency? =
        dependencies.add(apiConfigurationName, dependencyNotation)

    public fun implementation(dependencyNotation: Any): Dependency? =
        dependencies.add(implementationConfigurationName, dependencyNotation)

    public fun compileOnly(dependencyNotation: Any): Dependency? =
        dependencies.add(compileOnlyConfigurationName, dependencyNotation)

    public fun runtimeOnly(dependencyNotation: Any): Dependency? =
        dependencies.add(runtimeOnlyConfigurationName, dependencyNotation)
}
