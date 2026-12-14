package com.javiersc.hubdle.project.kotlin.android

import com.android.build.api.dsl.AndroidSourceSet
import com.android.build.api.dsl.LibraryExtension
import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import dev.detekt.gradle.extensions.DetektExtension
import hubdle
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.test.Test
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.the
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.ExplicitApiMode
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.powerassert.gradle.PowerAssertGradleExtension

internal class KotlinAndroidLibraryTest : GradleProjectTest() {

    @Test
    fun `android library uses the Android Gradle plugin built-in Kotlin`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle -> hubdle.kotlin { kotlin -> kotlin.android { it.library() } } }
            project.evaluate()

            pluginManager.hasPlugin("com.android.library").shouldBeTrue()
            pluginManager.hasPlugin("org.jetbrains.kotlin.android").shouldBeFalse()
            extensions
                .getByType<KotlinProjectExtension>()
                .shouldBeInstanceOf<KotlinAndroidProjectExtension>()

            val android: LibraryExtension = the()
            android.compileSdk.shouldBe(37)
            android.compileSdkMinor.shouldBe(1)
            android.defaultConfig.minSdk.shouldBe(24)
            android.namespace.shouldBe("com.javiersc.sandbox.project")
            android.buildFeatures.compose.shouldBe(false)
            android.buildFeatures.shaders.shouldBe(false)

            tasks.names.shouldContainAll("compileDebugKotlin", "compileReleaseKotlin")
        }
    }

    @Test
    fun `android library source directories`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle -> hubdle.kotlin { kotlin -> kotlin.android { it.library() } } }
            project.evaluate()

            val main: AndroidSourceSet = the<LibraryExtension>().sourceSets.getByName("main")
            main.kotlin.directories
                .toSet()
                .shouldBe(setOf("main/java", "main/kotlin", generatedDir("main/kotlin")))
            main.java.directories.toSet().shouldBe(setOf("main/java", generatedDir("main/java")))
            main.res.directories.toSet().shouldBe(setOf("main/res", generatedDir("main/res")))
            main.resources.directories
                .toSet()
                .shouldBe(setOf("main/resources", generatedDir("main/resources")))
            main.assets.directories
                .toSet()
                .shouldBe(setOf("main/assets", generatedDir("main/assets")))

            val test: AndroidSourceSet = the<LibraryExtension>().sourceSets.getByName("test")
            test.kotlin.directories.toSet().shouldContain("test/kotlin")
            val androidTest: AndroidSourceSet =
                the<LibraryExtension>().sourceSets.getByName("androidTest")
            androidTest.kotlin.directories.toSet().shouldContain("androidTest/kotlin")
        }
    }

    @Test
    fun `android library compiler options`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.explicitApi()
                    config.languageSettings { it.experimentalCoroutinesApi() }
                }
                hubdle.kotlin { kotlin ->
                    kotlin.android { android ->
                        android.library { library ->
                            library.features { it.jvmVersion(JavaVersion.VERSION_17) }
                        }
                    }
                }
            }
            project.evaluate()

            val kotlin: KotlinAndroidProjectExtension = the()
            kotlin.explicitApi.shouldBe(ExplicitApiMode.Strict)
            kotlin.compilerOptions.jvmTarget.get().shouldBe(JvmTarget.JVM_17)
            kotlin.compilerOptions.optIn
                .get()
                .shouldContain("kotlinx.coroutines.ExperimentalCoroutinesApi")

            val compileOptions = the<LibraryExtension>().compileOptions
            compileOptions.sourceCompatibility.shouldBe(JavaVersion.VERSION_17)
            compileOptions.targetCompatibility.shouldBe(JavaVersion.VERSION_17)
        }
    }

    @Test
    fun `android library features and dependencies`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.kotlin { kotlin ->
                    kotlin.android { android ->
                        android.library { library ->
                            library.features { features ->
                                features.compose()
                                features.coroutines()
                                features.serialization()
                            }
                            library.main { main ->
                                with(library) {
                                    main.dependencies { it.implementation("com.example:main:1.0") }
                                }
                            }
                            library.test { test ->
                                with(library) {
                                    test.dependencies { it.implementation("com.example:test:1.0") }
                                }
                            }
                        }
                    }
                }
            }
            project.evaluate()

            pluginManager.hasPlugin("org.jetbrains.kotlin.plugin.compose").shouldBeTrue()
            pluginManager.hasPlugin("org.jetbrains.kotlin.plugin.serialization").shouldBeTrue()
            pluginManager.hasPlugin("org.jetbrains.kotlin.plugin.power-assert").shouldBeTrue()
            the<LibraryExtension>().buildFeatures.compose.shouldBe(true)
            the<PowerAssertGradleExtension>().includedSourceSets.get().shouldBeEmpty()

            // The Hubdle catalog dependencies are covered by `KotlinAndroidTest`, as a
            // `ProjectBuilder` project has no version catalogs.
            dependencies("implementation").shouldContain("com.example:main")
            dependencies("testImplementation").shouldContain("com.example:test")
        }
    }

    @Test
    fun `android library analysis, binary compatibility validator and publishing`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            version = "1.2.3"
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.analysis()
                    config.binaryCompatibilityValidator()
                    config.publishing()
                    config.versioning { it.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.android { it.library() } }
            }
            project.evaluate()

            the<DetektExtension>().source.files.shouldContain(projectDir.resolve("main/kotlin"))

            val fixChecks: Task = tasks.named("fixChecks").get()
            fixChecks.taskDependencies
                .getDependencies(fixChecks)
                .map(Task::getName)
                .shouldContain("updateKotlinAbi")

            the<PublishingExtension>()
                .publications
                .withType<MavenPublication>()
                .map { "${it.name}=${it.groupId}:${it.artifactId}:${it.version}" }
                .shouldContainExactly("maven=com.javiersc.sandbox:sandbox-project:1.2.3")
        }
    }
}

private const val SANDBOX_PATH: String = "kotlin/android"

private fun Project.generatedDir(path: String): String =
    layout.buildDirectory.dir("generated/$path").get().asFile.path

private fun Project.dependencies(configuration: String): List<String> =
    configurations.getByName(configuration).dependencies.map { "${it.group}:${it.name}" }
