package com.javiersc.hubdle.logic

import org.gradle.api.Project
import org.gradle.api.artifacts.Configuration
import org.gradle.api.artifacts.Dependency
import org.gradle.api.artifacts.ProjectDependency
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.withType
import org.gradle.plugin.devel.tasks.PluginUnderTestMetadata

/**
 * Adds the dependencies to the classpath of the plugin under test, as the Gradle TestKit
 * `withPluginClasspath()` only gets the runtime classpath of the plugin, which doesn't contain the
 * `compileOnly` plugins it uses, like the Android and the Kotlin Gradle plugins.
 */
public fun Project.pluginUnderTestClasspath(vararg dependencies: Provider<out Dependency>) {
    val classpath: Configuration = pluginUnderTestClasspath()
    for (dependency: Provider<out Dependency> in dependencies) {
        this.dependencies.addProvider(classpath.name, dependency)
    }
}

/** Adds the projects to the classpath of the plugin under test. */
public fun Project.pluginUnderTestClasspath(vararg projects: ProjectDependency) {
    val classpath: Configuration = pluginUnderTestClasspath()
    for (project: ProjectDependency in projects) {
        this.dependencies.add(classpath.name, project)
    }
}

private fun Project.pluginUnderTestClasspath(): Configuration =
    configurations.findByName(PLUGIN_UNDER_TEST_CLASSPATH)
        ?: configurations.create(PLUGIN_UNDER_TEST_CLASSPATH).also { configuration: Configuration ->
            configuration.isCanBeConsumed = false
            tasks.withType<PluginUnderTestMetadata>().configureEach {
                pluginClasspath.from(configuration)
            }
        }

private const val PLUGIN_UNDER_TEST_CLASSPATH = "pluginUnderTestClasspath"
