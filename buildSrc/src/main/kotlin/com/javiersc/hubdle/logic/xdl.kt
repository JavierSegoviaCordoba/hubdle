package com.javiersc.hubdle.logic

import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.TaskProvider

private const val XDL_GRADLE_PLUGIN_ID: String = "xdl-gradle-plugin"
private const val XDL_CODEGEN_TASK_NAME: String = "xdlCodegen"
private const val XDL_SCHEMAS_DIR: String = "main/xdl"
private const val XDL_OUTPUT_DIR: String = "generated/main"

private val XDL_SOURCES_CONSUMER_TASK_NAMES: Set<String> =
    setOf(
        "compileJava",
        "compileKotlin",
        "processResources",
        "sourcesJar",
        "kotlinSourcesJar",
    )

fun Project.xdl() {
    pluginManager.apply(XDL_GRADLE_PLUGIN_ID)
    val xdlCodegen: TaskProvider<Task> = tasks.named(XDL_CODEGEN_TASK_NAME)
    xdlCodegen.configure {
        val schemasDir: DirectoryProperty = property("schemasDir") as DirectoryProperty
        schemasDir.set(layout.projectDirectory.dir(XDL_SCHEMAS_DIR))
        val outputDir: DirectoryProperty = property("outputDir") as DirectoryProperty
        outputDir.set(layout.buildDirectory.dir(XDL_OUTPUT_DIR))
    }
    tasks
        .named { name -> name in XDL_SOURCES_CONSUMER_TASK_NAMES }
        .configureEach { dependsOn(xdlCodegen) }
}
