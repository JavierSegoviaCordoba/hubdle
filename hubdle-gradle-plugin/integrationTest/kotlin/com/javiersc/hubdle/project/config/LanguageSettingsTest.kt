package com.javiersc.hubdle.project.config

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.kotlin.HubdleKotlinExtension
import hubdle
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotBeEmpty
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.kotlin.dsl.the
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet
import org.jetbrains.kotlin.gradle.tasks.KotlinCompilationTask

internal class LanguageSettingsTest : GradleProjectTest() {

    @Test
    fun `opt-ins and language settings in every source set and compilation of a jvm project`() {
        languageSettingsTest(
            kotlin = { kotlin ->
                kotlin.jvm { jvm ->
                    jvm.testFixtures()
                    jvm.integrationTest()
                    jvm.functionalTest()
                }
            },
            checkCompileTasks = true,
        ) {
            sourceSetNames()
                .shouldContainAll(
                    "main",
                    "test",
                    "testFixtures",
                    "integrationTest",
                    "functionalTest",
                )
        }
    }

    @Test
    fun `opt-ins and language settings in every source set of a multiplatform project`() {
        languageSettingsTest(
            kotlin = { kotlin ->
                kotlin.multiplatform { multiplatform ->
                    multiplatform.jvm()
                    multiplatform.linux { linux -> linux.linuxX64() }
                }
            },
            checkCompileTasks = false,
        ) {
            sourceSetNames()
                .shouldContainAll(
                    "commonMain",
                    "commonTest",
                    "jvmMain",
                    "jvmTest",
                    "linuxX64Main",
                    "linuxX64Test",
                )
        }
    }

    /**
     * In Kotlin Multiplatform, the Kotlin Gradle plugin passes the language settings of the source
     * sets to the compiler when it runs, not through the compiler options of the compile tasks, so
     * only the JVM compile tasks are checked with [checkCompileTasks].
     */
    private fun languageSettingsTest(
        kotlin: (HubdleKotlinExtension) -> Unit,
        checkCompileTasks: Boolean,
        test: Project.() -> Unit,
    ) {
        gradleProjectTest(name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.format { format -> format.isEnabled.set(false) }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                    config.languageSettings { settings ->
                        settings.experimentalStdlibApi()
                        settings.languageSettings { builder -> builder.progressiveMode = true }
                    }
                }
                hubdle.kotlin(kotlin)
            }

            project.evaluate()

            test()

            val sourceSets: List<KotlinSourceSet> = kotlinSourceSets()
            sourceSets.shouldNotBeEmpty()
            for (set: KotlinSourceSet in sourceSets) {
                set.languageSettings.optInAnnotationsInUse.shouldContain(EXPERIMENTAL_STDLIB_API)
                set.languageSettings.progressiveMode.shouldBeTrue()
            }

            if (!checkCompileTasks) return@gradleProjectTest
            val compilations: List<KotlinCompilationTask<*>> =
                tasks.withType<KotlinCompilationTask<*>>().toList()
            compilations.shouldNotBeEmpty()
            for (compilation: KotlinCompilationTask<*> in compilations) {
                compilation.compilerOptions.optIn.get().shouldContain(EXPERIMENTAL_STDLIB_API)
                compilation.compilerOptions.progressiveMode.get().shouldBeTrue()
            }
        }
    }

    private fun Project.kotlinSourceSets(): List<KotlinSourceSet> =
        the<KotlinProjectExtension>().sourceSets.toList()

    private fun Project.sourceSetNames(): List<String> =
        kotlinSourceSets().map { set: KotlinSourceSet -> set.name }

    private companion object {
        const val EXPERIMENTAL_STDLIB_API: String = "kotlin.ExperimentalStdlibApi"
    }
}
