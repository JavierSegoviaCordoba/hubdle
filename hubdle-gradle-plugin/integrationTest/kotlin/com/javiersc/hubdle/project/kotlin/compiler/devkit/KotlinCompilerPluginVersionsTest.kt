package com.javiersc.hubdle.project.kotlin.compiler.devkit

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle
import io.kotest.assertions.throwables.shouldThrowAny
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import java.io.File
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.the
import org.jetbrains.kotlin.compiler.plugin.devkit.BetaAndRc
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal class KotlinCompilerPluginVersionsTest : GradleProjectTest() {

    @Test
    fun `DevKit compiler plugin with the Kotlin range 2_4_0 to 2_5_0`() {
        gradleProjectTest(sandboxPath = RANGE_SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin ->
                    kotlin.compilerPlugin { compilerPlugin ->
                        compilerPlugin.generateTestsClass("com.kotlin.devkit.TestsGeneratorKt")
                        compilerPlugin.versionHierarchy { hierarchy ->
                            hierarchy.splitDev(2, 4, 20)
                        }
                        compilerPlugin.componentRegistrar("com.kotlin.devkit.DevKitPluginRegistrar")
                        compilerPlugin.commandLineProcessor("com.kotlin.devkit.DevKitPluginCLP")
                    }
                }
            }

            project.evaluate()

            devKitTargets.shouldContainExactly("k240", "k2410", "k2420", "k2421", "k250")

            val allTestsDependencies: List<String> = tasks.getByName("allTests").dependencyNames
            for (target in devKitTargets) allTestsDependencies.shouldContain("${target}Test")

            kotlinDirs("pre2420DevMain").shouldContain("pre2420Dev/main/kotlin")
            kotlinDirs("post2420DevMain").shouldContain("post2420Dev/main/kotlin")

            val versionGroups: List<String> = devKitTargets.map { target ->
                val dependsOn: Set<KotlinSourceSet> = kotlinSourceSet("${target}Main").dependsOn
                "$target=${dependsOn.map(KotlinSourceSet::getName).sorted()}"
            }
            versionGroups.shouldContainExactly(
                "k240=[cliMain, commonMain, pre2420DevMain]",
                "k2410=[cliMain, commonMain, pre2420DevMain]",
                "k2420=[cliMain, commonMain, post2420DevMain]",
                "k2421=[cliMain, commonMain, post2420DevMain]",
                "k250=[cliMain, commonMain, post2420DevMain]",
            )
        }
    }

    @Test
    fun `DevKit compiler plugin with the Kotlin version options`() {
        gradleProjectTest(sandboxPath = OPTIONS_SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin ->
                    kotlin.compilerPlugin { compilerPlugin ->
                        compilerPlugin.cliVersions("2.4.20", "2.4.20", BetaAndRc.LATEST)
                        compilerPlugin.testAgainst("2.4.10")
                        compilerPlugin.defaultTestVersion("2.4.21")
                        compilerPlugin.generateTests(false)
                        compilerPlugin.componentRegistrar("com.kotlin.devkit.DevKitPluginRegistrar")
                        compilerPlugin.commandLineProcessor("com.kotlin.devkit.DevKitPluginCLP")
                    }
                }
            }

            project.evaluate()

            devKitTargets.shouldContainExactly(
                "k2410",
                "k2420",
                "k2420_beta1",
                "k2420_beta2",
                "k2420_rc",
                "k2420_rc2",
                "k2420_rc3",
                "k2421",
            )

            tasks.getByName("defaultTest").dependencyNames.shouldContainExactly("k2421Test")
            tasks.named<Task>("k2421Test").get().enabled.shouldBe(true)
            tasks.named<Task>("generateTests").get().enabled.shouldBe(false)
        }
    }

    @Test
    fun `DevKit compiler plugin with a negative count of latest bootstrap versions`() {
        gradleProjectTest(sandboxPath = OPTIONS_SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")

            val error: Throwable = shouldThrowAny {
                hubdle { hubdle ->
                    hubdle.config { config ->
                        config.versioning { versioning -> versioning.isEnabled.set(false) }
                    }
                    hubdle.kotlin { kotlin ->
                        kotlin.compilerPlugin { compilerPlugin ->
                            compilerPlugin.useLatestBootstrap(count = -1)
                            compilerPlugin.generateTests(false)
                            compilerPlugin.componentRegistrar(
                                "com.kotlin.devkit.DevKitPluginRegistrar"
                            )
                            compilerPlugin.commandLineProcessor("com.kotlin.devkit.DevKitPluginCLP")
                        }
                    }
                }
                project.evaluate()
            }
            error.causes
                .map(Throwable::message)
                .shouldContain("`useLatestBootstrap` needs a count of 0 or more, but it is -1")
        }
    }

    private val Project.devKitTargets: List<String>
        get() =
            the<KotlinMultiplatformExtension>()
                .targets
                .names
                .filter { name -> DEVKIT_TARGET_REGEX.matches(name) }
                .sorted()

    private fun Project.kotlinSourceSet(name: String): KotlinSourceSet =
        the<KotlinMultiplatformExtension>().sourceSets.getByName(name)

    private fun Project.kotlinDirs(sourceSet: String): List<String> =
        kotlinSourceSet(sourceSet).kotlin.srcDirs.map { directory: File ->
            directory.relativeTo(projectDir).invariantSeparatorsPath
        }

    private val Task.dependencyNames: List<String>
        get() = taskDependencies.getDependencies(this).map(Task::getName)
}

private val DEVKIT_TARGET_REGEX: Regex = Regex("""^k\d\w*$""")

private const val RANGE_SANDBOX_PATH: String = "kotlin/compiler/devkit/k240-k250"

private const val OPTIONS_SANDBOX_PATH: String = "kotlin/compiler/devkit/k2421"

private val Throwable.causes: List<Throwable>
    get() = generateSequence(this, Throwable::cause).toList()
