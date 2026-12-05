package com.javiersc.hubdle.project.config.documentation.changelog

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.config.documentation.changelog.AddChangelogItemTask
import com.javiersc.hubdle.project.extensions.config.documentation.changelog.ApplyFormatChangelogTask
import com.javiersc.hubdle.project.extensions.config.documentation.changelog.MergeChangelogTask
import com.javiersc.hubdle.project.extensions.config.publishing.maven.HubdleConfigPublishingMavenPomExtension
import com.javiersc.hubdle.project.hubdle
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotBeBlank
import java.io.File
import java.time.LocalDate
import org.gradle.api.Project
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.the
import org.jetbrains.changelog.tasks.PatchChangelogTask

internal fun GradleProjectTest.changelogTest(sandboxPath: String, test: Project.() -> Unit) {
    hubdle(
        sandboxPath = sandboxPath,
        config = { hubdle ->
            hubdle.config { config ->
                config.documentation { documentation -> documentation.changelog() }
                config.versioning { versioning -> versioning.isEnabled.set(false) }
            }
        },
    ) {
        the<HubdleConfigPublishingMavenPomExtension>().scmUrl(SANDBOX_SCM_URL)
        test()
    }
}

internal val Project.addChangelogItemTask: AddChangelogItemTask
    get() = tasks.named<AddChangelogItemTask>(AddChangelogItemTask.NAME).get()

internal val Project.patchChangelogTask: PatchChangelogTask
    get() = tasks.named<PatchChangelogTask>(PATCH_CHANGELOG_TASK_NAME).get()

internal val Project.mergeChangelogTask: MergeChangelogTask
    get() = tasks.named<MergeChangelogTask>(MergeChangelogTask.NAME).get()

internal val Project.applyFormatChangelogTask: ApplyFormatChangelogTask
    get() = tasks.named<ApplyFormatChangelogTask>(ApplyFormatChangelogTask.NAME).get()

internal fun Project.testChangelog() {
    val changelog: String = projectDir.changelog.readText()
    val expectedChangelog: String =
        projectDir.changelogExpect
            .readText()
            .replace("{{ PLACEHOLDER_DATE }}", LocalDate.now().toString())
    changelog.shouldNotBeBlank()
    expectedChangelog.shouldNotBeBlank()
    changelog.shouldBe(expectedChangelog)
}

private val File.changelog: File
    get() = resolve("CHANGELOG.md")

private val File.changelogExpect: File
    get() = resolve("CHANGELOG_EXPECT.md")

private const val PATCH_CHANGELOG_TASK_NAME: String = "patchChangelog"

private const val SANDBOX_SCM_URL: String =
    "https://github.com/JavierSegoviaCordoba/sandbox-project"
