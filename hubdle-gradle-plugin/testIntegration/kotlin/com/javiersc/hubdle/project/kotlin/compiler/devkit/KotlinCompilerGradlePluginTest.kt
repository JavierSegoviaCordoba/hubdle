package com.javiersc.hubdle.project.kotlin.compiler.devkit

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

internal class KotlinCompilerGradlePluginTest : GradleProjectTest() {

    @Test
    fun `DevKit Gradle plugin functional tests are in the Hubdle layout`() {
        devKitProjectsTest { rootProject: Project ->
            gradleProjectTest(name = "example-gradle-plugin", parent = rootProject) {
                pluginManager.apply("com.javiersc.hubdle")
                hubdle { hubdle -> hubdle.exampleGradlePlugin() }

                project.evaluate()

                val sourceSets: List<String> = kotlinSourceSets
                sourceSets.shouldContain(
                    "functionalTest " +
                        "kotlin=[build/generated/functionalTest/kotlin, " +
                        "build/generated/sources/buildConfig/functionalTest, functionalTest/kotlin] " +
                        "resources=[build/generated/functionalTest/resources, functionalTest/resources]"
                )
                sourceSets.filter { sourceSet -> sourceSet.contains("src/") }.shouldBeEmpty()
                sourceSets
                    .filter { sourceSet -> sourceSet.contains("functionalTest/") }
                    .filterNot { sourceSet -> sourceSet.startsWith("functionalTest ") }
                    .shouldBeEmpty()
            }
        }
    }

    private fun devKitProjectsTest(test: (rootProject: Project) -> Unit) {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            val rootProject: Project = this

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
            }

            project.evaluate()

            gradleProjectTest(name = "example-compiler", parent = rootProject) {
                pluginManager.apply("com.javiersc.hubdle")
                hubdle { hubdle ->
                    hubdle.config { config ->
                        config.versioning { versioning -> versioning.isEnabled.set(false) }
                    }
                    hubdle.kotlin { kotlin ->
                        kotlin.compilerPlugin { compilerPlugin ->
                            compilerPlugin.componentRegistrar(
                                "com.kotlin.devkit.DevKitPluginRegistrar"
                            )
                            compilerPlugin.commandLineProcessor("com.kotlin.devkit.DevKitPluginCLP")
                        }
                    }
                }

                project.evaluate()
            }

            test(rootProject)
        }
    }

    private fun HubdleExtension.exampleGradlePlugin() {
        config { config -> config.versioning { versioning -> versioning.isEnabled.set(false) } }
        kotlin { kotlin ->
            kotlin.jvm()
        }
        gradle { gradle ->
            gradle.plugin { plugin ->
                plugin.gradlePlugin { gradlePlugin ->
                    gradlePlugin.plugins.create("example") { example ->
                        example.id = "com.kotlin.devkit.example"
                        example.implementationClass = "com.kotlin.devkit.ExampleGradlePlugin"
                    }
                }
                plugin.compilerPluginDevKit { devKit -> devKit.compilerPlugin(":example-compiler") }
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

private const val SANDBOX_PATH: String = "kotlin/compiler/devkit/k250"
