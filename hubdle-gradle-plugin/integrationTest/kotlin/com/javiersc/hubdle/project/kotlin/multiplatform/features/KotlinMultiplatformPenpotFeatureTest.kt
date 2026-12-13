package com.javiersc.hubdle.project.kotlin.multiplatform.features

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.HubdleKotlinMultiplatformPenpotFeatureExtension
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.HubdleKotlinMultiplatformPenpotFeatureExtension.Visibility
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot.tasks.CheckPenpotTokensTask
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot.tasks.GeneratePenpotTokensTask
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot.tasks.UpdatePenpotTokensTask
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpotTokenSpec
import hubdle
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import java.io.File
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

internal class KotlinMultiplatformPenpotFeatureTest : GradleProjectTest() {

    @Test
    fun `penpot tasks and their wiring 1`() {
        penpotProject {
            dependencyNames("check").shouldContain(CheckPenpotTokensTask.NAME)
            dependencyNames("fixChecks").shouldContain(UpdatePenpotTokensTask.NAME)
            dependencyNames("generate").shouldContain(GeneratePenpotTokensTask.NAME)
            dependencyNames("prepareKotlinIdeaImport").shouldContain(GeneratePenpotTokensTask.NAME)

            val generatedDir: File =
                layout.buildDirectory.dir("generated/penpot/kotlin").get().asFile
            extensions
                .getByType<KotlinMultiplatformExtension>()
                .sourceSets
                .getByName("commonMain")
                .kotlin
                .srcDirs
                .shouldContain(generatedDir)

            val check: CheckPenpotTokensTask = checkTask()
            check.mustRunAfter
                .getDependencies(check)
                .map(Task::getName)
                .shouldContain(UpdatePenpotTokensTask.NAME)
            val generate: GeneratePenpotTokensTask = generateTask()
            generate.mustRunAfter
                .getDependencies(generate)
                .map(Task::getName)
                .shouldContain(UpdatePenpotTokensTask.NAME)
        }
    }

    @Test
    fun `penpot defaults 1`() {
        penpotProject(penpot = { penpot -> penpot.fileId("file-1") }) {
            val check: CheckPenpotTokensTask = checkTask()
            check.server.get().shouldBe("https://design.penpot.app")
            check.fileId.get().shouldBe("file-1")
            check.tokensFile.get().asFile.shouldBe(tokensFile)

            val update: UpdatePenpotTokensTask =
                tasks.named<UpdatePenpotTokensTask>(UpdatePenpotTokensTask.NAME).get()
            update.tokensFile.get().asFile.shouldBe(tokensFile)

            val generate: GeneratePenpotTokensTask = generateTask()
            generate.tokensFile.get().asFile.shouldBe(tokensFile)
            generate.packageName.get().shouldBe("com.knorvic.sandbox.project")
            generate.themeName.get().shouldBe("SandboxProject")
            generate.tokenVisibility.get().shouldBe("private")
            generate.material3.get().shouldBe(false)
        }
    }

    @Test
    fun `penpot options 1`() {
        penpotProject(
            penpot = { penpot ->
                penpot.server("https://penpot.knorvic.com")
                penpot.fileId("c6001e88-639f-8114-8008-4a9ffa926d72")
                penpot.packageName("com.knorvic.design")
                penpot.name("Knorvic")
                penpot.tokensFile("design/tokens.json")
                penpot.tokenVisibility(Visibility.Internal)
                penpot.material3 { material3 ->
                    material3.color("color.danger", slot = "error")
                    material3.typography("type.heading", slot = "headlineMedium")
                    material3.shape("radius.full", slot = "extraLarge")
                }
            }
        ) {
            checkTask().server.get().shouldBe("https://penpot.knorvic.com")
            checkTask().tokensFile.get().asFile.shouldBe(projectDir.resolve("design/tokens.json"))

            val generate: GeneratePenpotTokensTask = generateTask()
            generate.packageName.get().shouldBe("com.knorvic.design")
            generate.themeName.get().shouldBe("Knorvic")
            generate.tokenVisibility.get().shouldBe("internal")
            generate.material3.get().shouldBe(true)
            generate.material3Colors.get().shouldBe(mapOf("color.danger" to "error"))
            generate.material3Typography.get().shouldBe(mapOf("type.heading" to "headlineMedium"))
            generate.material3Shapes.get().shouldBe(mapOf("radius.full" to "extraLarge"))
        }
    }

    @Test
    fun `penpot requires compose 1`() {
        penpotProject(compose = false) {
            tasks.names.shouldNotContain(GeneratePenpotTokensTask.NAME)
            tasks.names.shouldNotContain(CheckPenpotTokensTask.NAME)
            tasks.names.shouldNotContain(UpdatePenpotTokensTask.NAME)
        }
    }

    @Test
    fun `penpot tasks skip locally without a token and run in CI 1`() {
        penpotProject {
            val task: Task = checkTask()
            val token: Provider<String> = providers.provider { "token" }
            val noToken: Provider<String> = providers.provider<String> { null }
            val ci: Provider<Boolean> = providers.provider { true }
            val local: Provider<Boolean> = providers.provider { false }

            penpotTokenSpec(task.name, noToken, local).isSatisfiedBy(task).shouldBe(false)
            penpotTokenSpec(task.name, noToken, ci).isSatisfiedBy(task).shouldBe(true)
            penpotTokenSpec(task.name, token, local).isSatisfiedBy(task).shouldBe(true)
        }
    }

    private val Project.tokensFile: File
        get() = projectDir.resolve("common/main/penpot/tokens.json")

    private fun penpotProject(
        compose: Boolean = true,
        penpot: (HubdleKotlinMultiplatformPenpotFeatureExtension) -> Unit = { it.fileId("file-1") },
        test: Project.() -> Unit,
    ) {
        gradleProjectTest(name = "sandbox-project") {
            group = "com.knorvic"

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin ->
                    kotlin.multiplatform { multiplatform ->
                        multiplatform.features { features ->
                            if (compose) features.compose()
                            features.penpot(penpot)
                        }
                        multiplatform.jvm()
                    }
                }
            }

            project.evaluate()

            test()
        }
    }

    private fun Project.checkTask(): CheckPenpotTokensTask =
        tasks.named<CheckPenpotTokensTask>(CheckPenpotTokensTask.NAME).get()

    private fun Project.generateTask(): GeneratePenpotTokensTask =
        tasks.named<GeneratePenpotTokensTask>(GeneratePenpotTokensTask.NAME).get()

    private fun Project.dependencyNames(taskName: String): List<String> {
        val task: Task = tasks.named(taskName).get()
        return task.taskDependencies.getDependencies(task).map(Task::getName)
    }
}
