package com.javiersc.hubdle.project.config.documentation.changelog

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project._utils.commitAndCheckout
import com.javiersc.hubdle.project.extensions.config.documentation.changelog.AddChangelogItemTask
import kotlin.test.Test
import org.gradle.api.Project

internal class AddChangelogItemTest : GradleProjectTest() {

    @Test
    fun `added 1`() {
        changelogTest("$BASE_PATH/sandbox-added-1") {
            project.evaluate()
            addChangelogItem { task -> task.added.set("new added") }
            testChangelog()
        }
    }

    @Test
    fun `changed 1`() {
        changelogTest("$BASE_PATH/sandbox-changed-1") {
            project.evaluate()
            addChangelogItem { task -> task.changed.set("new changed") }
            testChangelog()
        }
    }

    @Test
    fun `deprecated 1`() {
        changelogTest("$BASE_PATH/sandbox-deprecated-1") {
            project.evaluate()
            addChangelogItem { task -> task.deprecated.set("new deprecated") }
            testChangelog()
        }
    }

    @Test
    fun `removed 1`() {
        changelogTest("$BASE_PATH/sandbox-removed-1") {
            project.evaluate()
            addChangelogItem { task -> task.removed.set("new removed") }
            testChangelog()
        }
    }

    @Test
    fun `fixed 1`() {
        changelogTest("$BASE_PATH/sandbox-fixed-1") {
            project.evaluate()
            addChangelogItem { task -> task.fixed.set("new fixed") }
            testChangelog()
        }
    }

    @Test
    fun `updated 1`() {
        changelogTest("$BASE_PATH/sandbox-updated-1") {
            project.evaluate()
            addChangelogItem { task -> task.updated.set("new updated") }
            testChangelog()
        }
    }

    @Test
    fun `renovate 1`() {
        changelogTest("$BASE_PATH/sandbox-renovate-1") {
            project.evaluate()
            addChangelogItem { task -> task.renovate.set(renovateBody) }
            testChangelog()
        }
    }

    @Test
    fun `renovate 2`() {
        changelogTest("$BASE_PATH/sandbox-renovate-2") {
            project.evaluate()
            addChangelogItem { task -> task.renovate.set(renovateBody) }
            testChangelog()
        }
    }

    @Test
    fun `renovate 3`() {
        changelogTest("$BASE_PATH/sandbox-renovate-3") {
            project.evaluate()
            addChangelogItem { task -> task.renovatePath.set("body.txt") }
            testChangelog()
        }
    }

    @Test
    fun `renovate 4`() {
        changelogTest("$BASE_PATH/sandbox-renovate-4") {
            projectDir.commitAndCheckout(
                message =
                    """
                    | datasource | package                                                   | from  | to  |
                    | ---------- | --------------------------------------------------------- | ----- | --- |
                    | maven      | com.gradle.enterprise:com.gradle.enterprise.gradle.plugin | 3.6.4 | 3.7 |
                    """
                        .trimIndent()
            )
            project.evaluate()
            addChangelogItem { task -> task.renovateCommitTable.set(true) }
            testChangelog()
        }
    }

    @Test
    fun `renovate 5`() {
        changelogTest("$BASE_PATH/sandbox-renovate-5") {
            projectDir.commitAndCheckout(
                message =
                    """
                    | datasource | package                                                   | from  | to    |
                    | ---------- | --------------------------------------------------------- | ----- | ----- |
                    | maven      | com.gradle.enterprise:com.gradle.enterprise.gradle.plugin | 3.6.4 | 3.7   |
                    | maven      | com.javiersc.mokoki:mokoki-core                           | 1.0.0 | 1.0.1 |
                    | maven      | com.javiersc.either:either-core                           | 2.0.1 | 2.0.2 |
                    | maven      | com.javiersc.either:either-core                           | 2.0.1 | 2.0.2 |
                    """
                        .trimIndent()
            )
            project.evaluate()
            addChangelogItem { task -> task.renovateCommitTable.set(true) }
            testChangelog()
        }
    }

    @Test
    fun `renovate 6`() {
        changelogTest("$BASE_PATH/sandbox-renovate-6") {
            projectDir.commitAndCheckout(
                message =
                    """
                    | datasource | package                                                   | from  | to    |
                    | ---------- | --------------------------------------------------------- | ----- | ----- |
                    | maven      | com.javiersc.mokoki:mokoki-core                           | 1.0.0 | 1.0.1 |
                    """
                        .trimIndent()
            )
            project.evaluate()
            addChangelogItem { task -> task.renovateCommitTable.set(true) }
            testChangelog()
        }
    }

    @Test
    fun `renovate 7`() {
        changelogTest("$BASE_PATH/sandbox-renovate-7") {
            projectDir.commitAndCheckout(
                message =
                    """
                    | datasource  | package       | from   | to     |
                    | ----------- | ------------- | ------ | ------ |
                    | github-tags | actions/cache | v2.1.6 | v2.1.7 |
                    | github-tags | actions/cache | v2.1.6 | v2.1.7 |
                    | github-tags | actions/cache | v2.1.6 | v2.1.7 |
                    | github-tags | actions/cache | v2.1.6 | v2.1.7 |
                    | github-tags | actions/cache | v2.1.6 | v2.1.7 |
                    | github-tags | actions/cache | v2.1.6 | v2.1.7 |
                    """
                        .trimIndent()
            )
            project.evaluate()
            addChangelogItem { task -> task.renovateCommitTable.set(true) }
            testChangelog()
        }
    }

    @Test
    fun `renovate 8`() {
        changelogTest("$BASE_PATH/sandbox-renovate-8") {
            projectDir.commitAndCheckout(
                message =
                    """
                    | datasource     | package | from  | to  |
                    | -------------- | ------- | ----- | --- |
                    | gradle-version | gradle  | 7.3.3 | 7.4 |
                    """
                        .trimIndent()
            )
            project.evaluate()
            addChangelogItem { task -> task.renovateCommitTable.set(true) }
            testChangelog()
        }
    }

    @Test
    fun `renovate 9`() {
        changelogTest("$BASE_PATH/sandbox-renovate-9") {
            projectDir.commitAndCheckout(
                message =
                    """

                    | datasource | package                                               | from                           | to                             |
                    | ---------- | ----------------------------------------------------- | ------------------------------ | ------------------------------ |
                    | maven      | com.javiersc.hubdle:com.javiersc.hubdle.gradle.plugin | 0.6.4+2.0.0-dev-17175-SNAPSHOT | 0.6.4+2.0.0-dev-18803-SNAPSHOT |
                    """
                        .trimIndent()
            )
            project.evaluate()
            addChangelogItem { task -> task.renovateCommitTable.set(true) }
            testChangelog()
        }
    }

    private fun Project.addChangelogItem(configure: (task: AddChangelogItemTask) -> Unit) {
        val addChangelogItemTask: AddChangelogItemTask = addChangelogItemTask
        configure(addChangelogItemTask)
        addChangelogItemTask.run()
        applyFormatChangelogTask.run()
    }

    private val Project.renovateBody: String
        get() = projectDir.resolve("RENOVATE.txt").readText().trim()

    private companion object {
        const val BASE_PATH: String = "config/documentation/changelog/add-changelog-item"
    }
}
