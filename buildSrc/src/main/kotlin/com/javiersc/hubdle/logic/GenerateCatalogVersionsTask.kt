package com.javiersc.hubdle.logic

import java.io.File
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.MapProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider

@CacheableTask
abstract class GenerateCatalogVersionsTask : DefaultTask() {

    @get:Input abstract val packageName: Property<String>

    @get:Input abstract val versions: MapProperty<String, String>

    @get:OutputDirectory abstract val outputDir: DirectoryProperty

    init {
        group = "build"
    }

    @TaskAction
    fun generate() {
        val packageName: String = packageName.get()
        val constants: String =
            versions.get().entries.joinToString("\n\n") { (name: String, version: String) ->
                "    const val $name: String = \"$version\""
            }
        val content: String =
            """
            |package $packageName
            |
            |internal object HubdleCatalogVersions {
            |
            |$constants
            |}
            |
            """
                .trimMargin()
        val outputDir: File = outputDir.get().asFile
        outputDir.deleteRecursively()
        outputDir
            .resolve(packageName.replace(".", "/"))
            .resolve("HubdleCatalogVersions.kt")
            .apply { parentFile.mkdirs() }
            .writeText(content)
    }

    companion object {
        const val NAME: String = "generateCatalogVersions"

        fun register(project: Project): TaskProvider<GenerateCatalogVersionsTask> =
            project.tasks.register(NAME, GenerateCatalogVersionsTask::class.java) {
                outputDir.set(project.layout.buildDirectory.dir("generated/catalog/kotlin"))
            }
    }
}
