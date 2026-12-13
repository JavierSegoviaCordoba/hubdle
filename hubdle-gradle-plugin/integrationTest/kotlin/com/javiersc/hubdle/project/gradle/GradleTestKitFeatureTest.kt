package com.javiersc.hubdle.project.gradle

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.kotlin.HubdleKotlinExtension
import hubdle
import io.kotest.matchers.collections.shouldContain
import kotlin.test.Test
import org.gradle.api.Project

/**
 * The projects a Gradle plugin can depend on, which `testKit()` installs for its functional tests.
 */
internal class GradleTestKitFeatureTest : GradleProjectTest() {

    @Test
    fun `test kit in a kotlin jvm project 1`() {
        testKitProjectTest { kotlin -> kotlin.jvm() }
    }

    @Test
    fun `test kit in a kotlin multiplatform project 1`() {
        testKitProjectTest { kotlin ->
            kotlin.multiplatform { multiplatform -> multiplatform.jvm() }
        }
    }

    @Test
    fun `test kit in a kotlin compiler plugin project 1`() {
        testKitProjectTest(sandboxPath = DEVKIT_SANDBOX_PATH) { kotlin ->
            kotlin.compilerPlugin { compilerPlugin ->
                compilerPlugin.componentRegistrar("com.kotlin.devkit.DevKitPluginRegistrar")
                compilerPlugin.commandLineProcessor("com.kotlin.devkit.DevKitPluginCLP")
            }
        }
    }

    @Test
    fun `test kit in a kotlin compiler library project 1`() {
        testKitProjectTest(sandboxPath = DEVKIT_SANDBOX_PATH) { kotlin -> kotlin.compilerLibrary() }
    }

    private fun testKitProjectTest(
        sandboxPath: String? = null,
        kotlin: (HubdleKotlinExtension) -> Unit,
    ) {
        gradleProjectTest(sandboxPath = sandboxPath, name = "sandbox") {
            group = "random.gradle.test"
            version = "9.8.3-alpha.4"

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.format { format -> format.isEnabled.set(false) }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.gradle { gradle -> gradle.testKit() }
                hubdle.kotlin(kotlin)
            }

            project.evaluate()

            installForFunctionalTest()
        }
    }

    private fun Project.installForFunctionalTest() {
        tasks.names.shouldContain("installForFunctionalTest")
    }
}

private const val DEVKIT_SANDBOX_PATH: String = "kotlin/compiler/devkit/k250"
