package com.javiersc.hubdle.logic

import java.io.StringReader
import java.util.Properties
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.tasks.testing.Test

private const val XDL_GRADLE_PLUGIN_ID: String = "xdl-gradle-plugin"
private const val XDL_CODEGEN_TASK_NAME: String = "xdlCodegen"
private const val XDL_SCHEMAS_DIR: String = "main/xdl"
private const val XDL_OUTPUT_DIR: String = "generated/main"
private const val XDL_GRADLE_VERSION_PROPERTY: String = "hubdle.xdl.gradle.version"
private const val GRADLE_WRAPPER_PROPERTIES: String = "gradle/wrapper/gradle-wrapper.properties"
private const val DISTRIBUTION_URL: String = "distributionUrl"

private val DISTRIBUTION_VERSION: Regex = Regex("gradle-(.+)-(bin|all)\\.zip$")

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
    val gradleVersion: String = wrapperGradleVersion()
    tasks.withType(Test::class.java).configureEach {
        systemProperty(XDL_GRADLE_VERSION_PROPERTY, gradleVersion)
    }
}

private fun Project.wrapperGradleVersion(): String {
    val wrapper: String =
        providers
            .fileContents(layout.settingsDirectory.file(GRADLE_WRAPPER_PROPERTIES))
            .asText
            .get()
    val properties: Properties = Properties().apply { load(StringReader(wrapper)) }
    val distributionUrl: String = properties.getProperty(DISTRIBUTION_URL).orEmpty()
    return checkNotNull(DISTRIBUTION_VERSION.find(distributionUrl)?.groupValues?.get(1)) {
        "The Gradle version is not in the '$DISTRIBUTION_URL' of '$GRADLE_WRAPPER_PROPERTIES'"
    }
}
