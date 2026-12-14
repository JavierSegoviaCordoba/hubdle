package com.javiersc.hubdle.settings

import com.javiersc.hubdle.project.extensions.shared.PluginId.JetbrainsDokka
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.project
import org.jetbrains.dokka.gradle.DokkaExtension
import org.jetbrains.dokka.gradle.engine.parameters.DokkaSourceSetSpec

/**
 * Applies Dokka to this project with its sources suppressed, so only the projects that enable the
 * `api()` documentation are documented, and makes the root project aggregate [projectPaths].
 */
internal fun Project.configureDokkaAggregation(projectPaths: List<String>) {
    pluginManager.apply(JetbrainsDokka.id)
    configure<DokkaExtension> {
        dokkaSourceSets.configureEach { set: DokkaSourceSetSpec -> set.suppress.set(true) }
    }
    if (path == isolated.rootProject.path) {
        dependencies {
            for (projectPath: String in projectPaths) "dokka"(project(projectPath))
        }
    }
}
