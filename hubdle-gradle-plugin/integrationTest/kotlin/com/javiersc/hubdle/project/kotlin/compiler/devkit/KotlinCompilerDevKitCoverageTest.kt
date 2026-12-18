package com.javiersc.hubdle.project.kotlin.compiler.devkit

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.settings.configureKoverInDevKitProjects
import hubdle
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import javax.inject.Inject
import kotlin.test.Test
import kotlinx.kover.gradle.aggregation.settings.dsl.KoverProjectExtension
import kotlinx.kover.gradle.aggregation.settings.dsl.ProjectInstrumentationSettings
import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.model.ObjectFactory
import org.gradle.kotlin.dsl.create
import org.gradle.kotlin.dsl.newInstance
import org.gradle.kotlin.dsl.the

/**
 * The Kover settings plugin adds the `kover` extension and the `koverGenerateArtifact` task to
 * every project when the coverage is enabled, and a settings plugin can't be applied here, so an
 * extension and a task with the same names stand in.
 */
internal class KotlinCompilerDevKitCoverageTest : GradleProjectTest() {

    @Test
    fun `DevKit compiler library with coverage doesn't instrument the Kotlin compiler`() {
        devKitProjectWithCoverage { compilerLibrary ->
            compilerLibrary
                .the<KoverProjectExtension>()
                .instrumentation
                .excludedClasses
                .get()
                .shouldContainExactlyInAnyOrder(
                    "com.example.Settings*",
                    "org.jetbrains.kotlin.*",
                    "com.intellij.*",
                )
        }
    }

    @Test
    fun `DevKit compiler library with coverage generates the Kover artifact after compiling`() {
        devKitProjectWithCoverage { compilerLibrary ->
            val generateArtifact: Task = compilerLibrary.tasks.getByName("koverGenerateArtifact")
            generateArtifact.mustRunAfter
                .getDependencies(generateArtifact)
                .map(Task::getName)
                .shouldContainAll("compileEntryPointJava", "compileEntryPointKotlinK250")
        }
    }

    private fun devKitProjectWithCoverage(assertions: (Project) -> Unit) {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            val kover: KoverProjectExtension = extensions.create<TestKoverProjectExtension>("kover")
            kover.instrumentation.excludedClasses.convention(setOf("com.example.Settings*"))
            tasks.register("koverGenerateArtifact")
            configureKoverInDevKitProjects()

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.compilerLibrary() }
            }

            project.evaluate()

            assertions(project)
        }
    }
}

internal abstract class TestKoverProjectExtension @Inject constructor(objects: ObjectFactory) :
    KoverProjectExtension {

    override val instrumentation: ProjectInstrumentationSettings = objects.newInstance()

    override fun instrumentation(action: Action<ProjectInstrumentationSettings>) {
        action.execute(instrumentation)
    }
}

private const val SANDBOX_PATH: String = "kotlin/compiler/devkit/k250"
