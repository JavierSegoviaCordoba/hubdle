package com.javiersc.hubdle.project.kotlin.compiler.devkit

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.string.shouldContain
import java.io.File
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.kotlin.dsl.the
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal class KotlinCompilerLibraryTest : GradleProjectTest() {

    @Test
    fun `DevKit source sets are mapped to Hubdle layout`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.compilerLibrary() }
            }

            project.evaluate()

            val sourceSets: List<String> = kotlinSourceSets

            sourceSets.shouldContainAll(
                sourceSet(
                    name = "commonMain",
                    kotlin =
                        listOf(
                            "build/generated/common/main/kotlin",
                            "build/generated/sources/buildConfig/main",
                            "common/main/kotlin",
                        ),
                    resources =
                        listOf("build/generated/common/main/resources", "common/main/resources"),
                ),
                sourceSet(
                    name = "commonTestFixtures",
                    kotlin =
                        listOf(
                            "build/generated/common/testFixtures/kotlin",
                            "build/generated/sources/buildConfig/commonTestFixtures",
                            "common/testFixtures/kotlin",
                        ),
                    resources =
                        listOf(
                            "build/generated/common/testFixtures/resources",
                            "common/testFixtures/resources",
                        ),
                ),
                sourceSet(
                    name = "commonTest",
                    kotlin =
                        listOf(
                            "build/generated/common/test/kotlin",
                            "build/generated/sources/buildConfig/test",
                            "common/test/kotlin",
                        ),
                    resources = listOf("common/test/data"),
                ),
                sourceSet(
                    name = "cliMain",
                    kotlin =
                        listOf(
                            "build/generated/cli/main/kotlin",
                            "build/generated/sources/buildConfig/cliMain",
                            "cli/main/kotlin",
                        ),
                    resources = listOf("build/generated/cli/main/resources", "cli/main/resources"),
                ),
                sourceSet(
                    name = "jsTest",
                    kotlin =
                        listOf(
                            "build/generated/js/test/kotlin",
                            "build/generated/sources/buildConfig/jsTest",
                            "js/test/kotlin",
                        ),
                    resources = listOf("js/test/data"),
                ),
                sourceSet(
                    name = "generateTests",
                    kotlin =
                        listOf(
                            "build/generated/common/generateTests/kotlin",
                            "build/generated/sources/buildConfig/generateTests",
                            "common/generateTests/kotlin",
                        ),
                    resources =
                        listOf(
                            "build/generated/common/generateTests/resources",
                            "common/generateTests/resources",
                        ),
                ),
                sourceSet(
                    name = "generateTestsCli",
                    kotlin =
                        listOf(
                            "build/generated/cli/generateTests/kotlin",
                            "build/generated/sources/buildConfig/generateTestsCli",
                            "cli/generateTests/kotlin",
                        ),
                    resources =
                        listOf(
                            "build/generated/cli/generateTests/resources",
                            "cli/generateTests/resources",
                        ),
                ),
                sourceSet(
                    name = "${TARGET}GenerateTests",
                    kotlin =
                        listOf(
                            "build/generated/sources/buildConfig/${TARGET}GenerateTests",
                            "js/generateTests/kotlin",
                        ),
                    resources = listOf("js/generateTests/resources"),
                ),
                sourceSet(name = "${TARGET}Main", kotlin = emptyList(), resources = emptyList()),
                sourceSet(
                    name = "${TARGET}Test",
                    kotlin = listOf("build/test-gen/$TARGET"),
                    resources = emptyList(),
                ),
                sourceSet(
                    name = "entryPoint",
                    kotlin = listOf("build/generated/sources/buildConfig/entryPoint"),
                    resources = listOf("build/compiler-plugin-devkit/generated-resources"),
                ),
            )

            sourceSets
                .filter { sourceSet -> sourceSet.contains("[src/") || sourceSet.contains(" src/") }
                .shouldBeEmpty()
        }
    }

    @Test
    fun `DevKit compiler library fails without the DevKit settings plugin`() {
        gradleProjectTest(name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")

            val exception: IllegalStateException =
                shouldThrow<IllegalStateException> {
                    hubdle { hubdle ->
                        hubdle.config { config ->
                            config.versioning { versioning -> versioning.isEnabled.set(false) }
                        }
                        hubdle.kotlin { kotlin -> kotlin.compilerLibrary() }
                    }
                    project.evaluate()
                }
            exception.message
                .shouldNotBeNull()
                .shouldContain("The Kotlin Compiler Plugin DevKit needs its settings plugin")
        }
    }

    @Test
    fun `DevKit compiler library fails with cliMaxVersion and without cliMinVersion`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")

            val exception: IllegalStateException =
                shouldThrow<IllegalStateException> {
                    hubdle { hubdle ->
                        hubdle.config { config ->
                            config.versioning { versioning -> versioning.isEnabled.set(false) }
                        }
                        hubdle.kotlin { kotlin ->
                            kotlin.compilerLibrary { compilerLibrary ->
                                compilerLibrary.cliMaxVersion.set("2.5.0")
                            }
                        }
                    }
                    project.evaluate()
                }
            exception.message
                .shouldNotBeNull()
                .shouldContain("`cliMaxVersion` and `cliBetaAndRc` need `cliMinVersion`")
        }
    }

    private val Project.kotlinSourceSets: List<String>
        get() =
            the<KotlinMultiplatformExtension>().sourceSets.sortedBy(KotlinSourceSet::getName).map {
                sourceSet ->
                sourceSet(
                    name = sourceSet.name,
                    kotlin = sourceSet.kotlin.srcDirs.relativeTo(projectDir),
                    resources = sourceSet.resources.srcDirs.relativeTo(projectDir),
                )
            }
}

private fun Set<File>.relativeTo(projectDir: File): List<String> = map { file ->
    file.relativeTo(projectDir).invariantSeparatorsPath
}
    .sorted()

private fun sourceSet(name: String, kotlin: List<String>, resources: List<String>): String =
    "$name kotlin=$kotlin resources=$resources"

private const val SANDBOX_PATH: String = "kotlin/compiler/devkit/k250"

private const val TARGET: String = "k250"
