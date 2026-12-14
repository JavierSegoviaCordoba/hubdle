package com.javiersc.hubdle.project.kotlin.android

import com.android.build.api.dsl.AndroidSourceSet
import com.android.build.api.dsl.ApplicationExtension
import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.shared.features.tasks.GenerateProjectDataTask
import hubdle
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.test.Test
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.the
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension

internal class KotlinAndroidApplicationTest : GradleProjectTest() {

    @Test
    fun `android application uses the Android Gradle plugin built-in Kotlin`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle -> hubdle.kotlin { kotlin -> kotlin.android { it.application() } } }
            project.evaluate()

            pluginManager.hasPlugin("com.android.application").shouldBeTrue()
            pluginManager.hasPlugin("org.jetbrains.kotlin.android").shouldBeFalse()
            extensions
                .getByType<KotlinProjectExtension>()
                .shouldBeInstanceOf<KotlinAndroidProjectExtension>()

            val android: ApplicationExtension = the()
            android.compileSdk.shouldBe(37)
            android.compileSdkMinor.shouldBe(1)
            android.namespace.shouldBe("com.javiersc.sandbox.project")
            android.defaultConfig.applicationId.shouldBe("com.javiersc.sandbox.project")
            android.defaultConfig.minSdk.shouldBe(24)
            android.defaultConfig.targetSdk.shouldBe(37)
            android.defaultConfig.versionCode.shouldBe(1)
            android.defaultConfig.versionName.shouldBe("0.1.0")
            android.buildFeatures.shaders.shouldBe(false)

            val main: AndroidSourceSet = android.sourceSets.getByName("main")
            main.kotlin.directories.toSet().shouldContainAll("main/java", "main/kotlin")
            main.res.directories.toSet().shouldContain("main/res")

            tasks.names.shouldContainAll("compileDebugKotlin", "compileReleaseKotlin")
        }
    }

    @Test
    fun `android application sdk versions`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.kotlin { kotlin ->
                    kotlin.android { android ->
                        android.compileSdk.set(36)
                        android.minSdk.set(26)
                        android.targetSdk.set(35)
                        android.application()
                    }
                }
            }
            project.evaluate()

            val android: ApplicationExtension = the()
            android.compileSdk.shouldBe(36)
            android.compileSdkMinor.shouldBe(null)
            android.defaultConfig.minSdk.shouldBe(26)
            android.defaultConfig.targetSdk.shouldBe(35)
        }
    }

    @Test
    fun `android application compose`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.kotlin { kotlin ->
                    kotlin.android { android ->
                        android.application { application ->
                            application.features { it.compose() }
                            application.main { main ->
                                with(application) {
                                    main.dependencies { it.implementation("com.example:main:1.0") }
                                }
                            }
                        }
                    }
                }
            }
            project.evaluate()

            pluginManager.hasPlugin("org.jetbrains.kotlin.plugin.compose").shouldBeTrue()
            the<ApplicationExtension>().buildFeatures.compose.shouldBe(true)
            configurations
                .getByName("implementation")
                .dependencies
                .map { "${it.group}:${it.name}" }
                .shouldContain("com.example:main")
        }
    }

    @Test
    fun `android application generated project data`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config -> config.projectConfig() }
                hubdle.kotlin { kotlin -> kotlin.android { it.application() } }
            }
            project.evaluate()

            // The Android Gradle plugin Variant API adds the generated directory to the variants
            tasks
                .named<GenerateProjectDataTask>(GenerateProjectDataTask.NAME)
                .get()
                .outputDir
                .get()
                .asFile
                .invariantSeparatorsPath
                .shouldContain("generated/kotlin/generateProjectData")
        }
    }
}

private const val SANDBOX_PATH: String = "kotlin/android"
