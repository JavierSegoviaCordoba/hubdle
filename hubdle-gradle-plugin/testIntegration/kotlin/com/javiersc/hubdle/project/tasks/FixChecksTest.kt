package com.javiersc.hubdle.project.tasks

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.api.Task

internal class FixChecksTest : GradleProjectTest() {

    @Test
    fun `fix checks yarn 1`() {
        gradleProjectTest(name = "sandbox-project") {
            configureFixChecksSandbox()
            fixChecksDependencyNames()
                .shouldContainExactlyInAnyOrder(
                    "applyFormat",
                    "updateKotlinAbi",
                    "kotlinUpgradeYarnLock",
                    "kotlinWasmUpgradeYarnLock",
                )
        }
    }

    @Test
    fun `fix checks npm 1`() {
        gradleProjectTest(name = "sandbox-project") {
            extensions.extraProperties.set("kotlin.js.yarn", "false")
            configureFixChecksSandbox()
            fixChecksDependencyNames()
                .shouldContainExactlyInAnyOrder(
                    "applyFormat",
                    "updateKotlinAbi",
                    "kotlinUpgradePackageLock",
                    "kotlinWasmUpgradePackageLock",
                )
        }
    }

    private fun Project.configureFixChecksSandbox() {
        pluginManager.apply("com.javiersc.hubdle")
        hubdle { hubdle ->
            hubdle.config { config ->
                config.format()
                config.binaryCompatibilityValidator()
                config.versioning { versioning -> versioning.isEnabled.set(false) }
            }
            hubdle.kotlin { kotlin ->
                kotlin.multiplatform { multiplatform ->
                    multiplatform.jvm()
                    multiplatform.js { js -> js.nodejs() }
                    multiplatform.wasm { wasm -> wasm.js { wasmJs -> wasmJs.nodejs() } }
                }
            }
        }
        project.evaluate()
    }

    private fun Project.fixChecksDependencyNames(): List<String> {
        val fixChecks: Task = tasks.named(FIX_CHECKS).get()
        return fixChecks.taskDependencies.getDependencies(fixChecks).map(Task::getName)
    }

    private companion object {
        const val FIX_CHECKS: String = "fixChecks"
    }
}
