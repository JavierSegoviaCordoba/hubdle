package com.javiersc.hubdle.project.extensions.config.analysis.tools

import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.file.ProjectLayout
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.property
import org.gradle.kotlin.dsl.register

@CacheableTask
public abstract class GenerateHubdleDetektConfigTask
@Inject
constructor(objects: ObjectFactory, layout: ProjectLayout) : DefaultTask() {

    init {
        group = "verification"
        description = "Generates the detekt config that Hubdle adds to the default one"
    }

    @get:Input
    public val config: Property<String> = objects.property<String>().convention(HubdleDetektConfig)

    @get:OutputFile
    public val configFile: RegularFileProperty =
        objects.fileProperty().convention(layout.buildDirectory.file(HubdleDetektConfigPath))

    @TaskAction
    public fun generate() {
        configFile.get().asFile.writeText(config.get())
    }

    public companion object {
        public const val NAME: String = "generateHubdleDetektConfig"

        public fun register(project: Project): TaskProvider<GenerateHubdleDetektConfigTask> =
            project.tasks.register<GenerateHubdleDetektConfigTask>(NAME)
    }
}

private const val HubdleDetektConfigPath = "hubdle/detekt/detekt.yml"

private val HubdleDetektConfig: String =
    """
    |naming:
    |  PackageNaming:
    |    packagePattern: '[a-z]+(\.[a-z_][A-Za-z0-9_]*)*'
    |"""
        .trimMargin()
