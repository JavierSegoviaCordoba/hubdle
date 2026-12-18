package com.example.testkit

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import org.gradle.testkit.runner.GradleRunner

class ExampleFunctionalTest {

    private val repository: String = System.getProperty("com.autonomousapps.plugin-under-test.repo")

    private val version: String = System.getProperty("com.autonomousapps.plugin-under-test.version")

    @Test
    fun `the plugin is applied from the functional test repository`() {
        val projectDir: File = sandbox()
        projectDir
            .resolve("build.gradle.kts")
            .writeText("""plugins { id("com.example.testkit") version "$version" }""")

        val output: String =
            GradleRunner.create().withProjectDir(projectDir).withArguments("greet").build().output

        assertContains(output, Greeting.MESSAGE)
    }

    @Test
    fun `the multiplatform runtime is resolved from the functional test repository`() {
        val projectDir: File = sandbox()
        projectDir
            .resolve("build.gradle.kts")
            .writeText(
                """
                |plugins { java }
                |
                |dependencies { implementation("com.example.testkit:example-runtime:$version") }
                |
                |val runtimeClasspath: FileCollection = configurations.runtimeClasspath.get()
                |
                |tasks.register("printRuntimeClasspath") {
                |    doLast { runtimeClasspath.forEach { file: File -> println(file.name) } }
                |}
                """
                    .trimMargin()
            )

        val output: String =
            GradleRunner.create()
                .withProjectDir(projectDir)
                .withArguments("printRuntimeClasspath")
                .build()
                .output

        assertContains(output, "example-runtime-jvm-$version.jar")
    }

    private fun sandbox(): File {
        val projectDir: File = createTempDirectory().toFile()
        projectDir
            .resolve("settings.gradle.kts")
            .writeText(
                """
                |pluginManagement {
                |    repositories {
                |        maven(url = "$repository")
                |        maven(url = "https://maven-central.storage-download.googleapis.com/maven2")
                |        mavenCentral()
                |    }
                |}
                |
                |dependencyResolutionManagement {
                |    repositories {
                |        maven(url = "$repository")
                |        maven(url = "https://maven-central.storage-download.googleapis.com/maven2")
                |        mavenCentral()
                |    }
                |}
                """
                    .trimMargin()
            )
        return projectDir
    }
}
