package com.javiersc.hubdle.project.kotlin.multiplatform.features

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import kotlin.test.Test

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
}
