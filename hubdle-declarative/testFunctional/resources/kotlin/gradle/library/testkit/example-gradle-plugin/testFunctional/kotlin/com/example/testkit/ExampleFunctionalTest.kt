package com.example.testkit

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import org.gradle.testkit.runner.GradleRunner

class ExampleFunctionalTest {

    @Test
    fun `the plugin is applied from the functional test repository`() {
        val repository: String = System.getProperty("com.autonomousapps.plugin-under-test.repo")
        val version: String = System.getProperty("com.autonomousapps.plugin-under-test.version")
        val projectDir: File = createTempDirectory().toFile()
        projectDir
            .resolve("settings.gradle.kts")
            .writeText(
                """
                |pluginManagement {
                |    repositories {
                |        maven(url = "$repository")
                |        mavenCentral()
                |    }
                |}
                |
                |dependencyResolutionManagement {
                |    repositories {
                |        maven(url = "$repository")
                |        mavenCentral()
                |    }
                |}
                """
                    .trimMargin()
            )
        projectDir
            .resolve("build.gradle.kts")
            .writeText("""plugins { id("com.example.testkit") version "$version" }""")

        val output: String =
            GradleRunner.create().withProjectDir(projectDir).withArguments("greet").build().output

        assertContains(output, Greeting.MESSAGE)
    }
}
