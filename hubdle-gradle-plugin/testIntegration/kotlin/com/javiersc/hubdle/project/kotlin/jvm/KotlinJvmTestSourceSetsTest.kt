package com.javiersc.hubdle.project.kotlin.jvm

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.kotlin.dsl.the

internal class KotlinJvmTestSourceSetsTest : GradleProjectTest() {

    @Test
    fun `testIntegration is configured without testFunctional`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.jvm { jvm -> jvm.testIntegration() } }
            }

            project.evaluate()

            sourceSetNames.shouldContain("testIntegration")
            sourceSetNames.shouldNotContain("testFunctional")
            taskNames.shouldContain("integrationTest")
            taskNames.shouldNotContain("functionalTest")
        }
    }

    @Test
    fun `testFunctional is configured without testIntegration`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.jvm { jvm -> jvm.testFunctional() } }
            }

            project.evaluate()

            sourceSetNames.shouldContain("testFunctional")
            sourceSetNames.shouldNotContain("testIntegration")
            taskNames.shouldContain("functionalTest")
            taskNames.shouldNotContain("integrationTest")
        }
    }

    private val Project.sourceSetNames: List<String>
        get() = the<SourceSetContainer>().names.toList()

    private val Project.taskNames: List<String>
        get() = tasks.names.toList()
}

private const val SANDBOX_PATH: String = "kotlin/jvm/testing"
