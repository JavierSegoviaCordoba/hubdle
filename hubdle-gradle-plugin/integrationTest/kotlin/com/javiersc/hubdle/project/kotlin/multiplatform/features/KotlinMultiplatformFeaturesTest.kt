package com.javiersc.hubdle.project.kotlin.multiplatform.features

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import java.io.File
import kotlin.test.Test
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.compose.resources.ResourcesExtension
import org.jetbrains.compose.resources.ResourcesExtension.ResourceClassGeneration
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal class KotlinMultiplatformFeaturesTest : GradleProjectTest() {

    @Test
    fun `compose 1`() {
        gradleProjectTest(name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.format { format -> format.isEnabled.set(false) }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin ->
                    kotlin.multiplatform { multiplatform ->
                        multiplatform.features { features -> features.compose() }
                        multiplatform.jvm()
                    }
                }
            }

            project.evaluate()

            pluginManager.hasPlugin("org.jetbrains.compose").shouldBeTrue()
            pluginManager.hasPlugin("org.jetbrains.kotlin.plugin.compose").shouldBeTrue()
        }
    }

    @Test
    fun `compose disabled by default 1`() {
        gradleProjectTest(name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.format { format -> format.isEnabled.set(false) }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin ->
                    kotlin.multiplatform { multiplatform -> multiplatform.jvm() }
                }
            }

            project.evaluate()

            pluginManager.hasPlugin("org.jetbrains.compose").shouldBeFalse()
            pluginManager.hasPlugin("org.jetbrains.kotlin.plugin.compose").shouldBeFalse()
        }
    }

    @Test
    fun `compose resources 1`() {
        gradleProjectTest(name = "sandbox-project") {
            val commonFont: File = projectDir.resolve("common/main/resources/compose/font/a.ttf")
            val jvmFont: File = projectDir.resolve("jvm/main/resources/compose/font/b.ttf")
            for (font in listOf(commonFont, jvmFont)) {
                font.parentFile.mkdirs()
                font.writeText("font")
            }

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.format { format -> format.isEnabled.set(false) }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin ->
                    kotlin.multiplatform { multiplatform ->
                        multiplatform.features { features ->
                            features.compose { compose ->
                                compose.compose {
                                    it.extensions.getByType<ResourcesExtension>().generateResClass =
                                        ResourceClassGeneration.Always
                                }
                            }
                        }
                        multiplatform.jvm()
                    }
                }
            }

            project.evaluate()

            val generated: File =
                layout.buildDirectory.dir("generated/compose/resourceGenerator/kotlin").get().asFile
            val sourceSets = extensions.getByType<KotlinMultiplatformExtension>().sourceSets
            sourceSets
                .getByName("commonMain")
                .kotlin
                .srcDirs
                .shouldContainAll(
                    projectDir.resolve("common/main/kotlin"),
                    generated.resolve("commonResClass"),
                    generated.resolve("commonMainResourceAccessors"),
                )
            sourceSets
                .getByName("jvmMain")
                .kotlin
                .srcDirs
                .shouldContain(generated.resolve("jvmMainResourceAccessors"))

            for (sourceSet in listOf("commonMain", "jvmMain")) {
                sourceSets.getByName(sourceSet).resources.files.shouldBeEmpty()
            }

            for ((sourceSet, font) in listOf("CommonMain" to commonFont, "JvmMain" to jvmFont)) {
                tasks
                    .getByName("copyNonXmlValueResourcesFor$sourceSet")
                    .inputs
                    .files
                    .files
                    .shouldContain(font)
            }
        }
    }
}
