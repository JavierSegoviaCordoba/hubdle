package com.javiersc.hubdle.project.gradle

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.HubdleExtension
import hubdle
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import java.io.File
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.kotlin.dsl.the
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal class GradleTestKitTest : GradleProjectTest() {

    @Test
    fun `TestKit functional tests are in the Hubdle layout`() {
        gradleProjectTest(name = "example-gradle-plugin") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle -> hubdle.exampleGradlePlugin(withFunctionalTest = false) }

            project.evaluate()

            val sourceSets: List<String> = kotlinSourceSets
            sourceSets.shouldContain(
                "functionalTest " +
                    "kotlin=[build/generated/functionalTest/kotlin, functionalTest/kotlin] " +
                    "resources=[build/generated/functionalTest/resources, functionalTest/resources]"
            )
            sourceSets.filter { sourceSet -> sourceSet.contains("src/") }.shouldBeEmpty()
            sourceSets
                .filter { sourceSet -> sourceSet.contains("functionalTest/") }
                .filterNot { sourceSet -> sourceSet.startsWith("functionalTest ") }
                .shouldBeEmpty()
        }
    }

    @Test
    fun `functionalTest configures the TestKit functional tests`() {
        gradleProjectTest(name = "example-gradle-plugin") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle -> hubdle.exampleGradlePlugin(withFunctionalTest = true) }

            project.evaluate()

            val sourceSets: List<String> = kotlinSourceSets
            sourceSets.shouldContain(
                "functionalTest " +
                    "kotlin=[build/generated/functionalTest/kotlin, functionalTest/kotlin] " +
                    "resources=[build/generated/functionalTest/resources, functionalTest/extra, functionalTest/resources]"
            )
            sourceSets.filter { sourceSet -> sourceSet.contains("src/") }.shouldBeEmpty()
            sourceSets
                .filter { sourceSet -> sourceSet.contains("functionalTest/") }
                .filterNot { sourceSet -> sourceSet.startsWith("functionalTest ") }
                .shouldBeEmpty()
        }
    }

    private fun HubdleExtension.exampleGradlePlugin(withFunctionalTest: Boolean) {
        config { config -> config.versioning { versioning -> versioning.isEnabled.set(false) } }
        kotlin { kotlin ->
            kotlin.jvm { jvm ->
                if (withFunctionalTest) {
                    jvm.functionalTest { functionalTest ->
                        functionalTest.resources.srcDir("functionalTest/extra")
                    }
                }
            }
        }
        gradle { gradle ->
            gradle.plugin { plugin ->
                plugin.gradlePlugin { gradlePlugin ->
                    gradlePlugin.plugins.create("example") { example ->
                        example.id = "com.example.testkit"
                        example.implementationClass = "com.example.testkit.ExamplePlugin"
                    }
                }
            }
        }
    }

    private val Project.kotlinSourceSets: List<String>
        get() =
            the<KotlinJvmProjectExtension>().sourceSets.sortedBy(KotlinSourceSet::getName).map {
                sourceSet: KotlinSourceSet ->
                val kotlin: List<String> = sourceSet.kotlin.srcDirs.relativeTo(projectDir)
                val resources: List<String> = sourceSet.resources.srcDirs.relativeTo(projectDir)
                "${sourceSet.name} kotlin=$kotlin resources=$resources"
            }
}

private fun Set<File>.relativeTo(projectDir: File): List<String> = map { file: File ->
    file.relativeTo(projectDir).invariantSeparatorsPath
}
    .sorted()
