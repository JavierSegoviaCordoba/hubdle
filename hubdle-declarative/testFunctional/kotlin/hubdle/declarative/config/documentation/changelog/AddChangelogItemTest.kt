package hubdle.declarative.config.documentation.changelog

import hubdle.platform.xdlSandbox
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.io.File
import kotlin.test.Test
import org.gradle.testkit.runner.BuildResult
import org.gradle.testkit.runner.TaskOutcome

internal class AddChangelogItemTest {

    @Test
    fun `added 1`() {
        addChangelogItemTest("sandbox-added-1", "--added", "new added")
    }

    @Test
    fun `changed 1`() {
        addChangelogItemTest("sandbox-changed-1", "--changed", "new changed")
    }

    @Test
    fun `deprecated 1`() {
        addChangelogItemTest("sandbox-deprecated-1", "--deprecated", "new deprecated")
    }

    @Test
    fun `removed 1`() {
        addChangelogItemTest("sandbox-removed-1", "--removed", "new removed")
    }

    @Test
    fun `fixed 1`() {
        addChangelogItemTest("sandbox-fixed-1", "--fixed", "new fixed")
    }

    @Test
    fun `updated 1`() {
        addChangelogItemTest("sandbox-updated-1", "--updated", "new updated")
    }

    @Test
    fun `renovate 1`() {
        renovateBodyTest("sandbox-renovate-1")
    }

    @Test
    fun `renovate 2`() {
        renovateBodyTest("sandbox-renovate-2")
    }

    @Test
    fun `renovate 3`() {
        addChangelogItemTest("sandbox-renovate-3", "--renovatePath", "body.txt")
    }

    @Test
    fun `renovate 4`() {
        renovateCommitTableTest(
            sandbox = "sandbox-renovate-4",
            message =
                """
                | datasource | package                                                   | from  | to  |
                | ---------- | --------------------------------------------------------- | ----- | --- |
                | maven      | com.gradle.enterprise:com.gradle.enterprise.gradle.plugin | 3.6.4 | 3.7 |
                """
                    .trimIndent(),
        )
    }

    @Test
    fun `renovate 5`() {
        renovateCommitTableTest(
            sandbox = "sandbox-renovate-5",
            message =
                """
                | datasource | package                                                   | from  | to    |
                | ---------- | --------------------------------------------------------- | ----- | ----- |
                | maven      | com.gradle.enterprise:com.gradle.enterprise.gradle.plugin | 3.6.4 | 3.7   |
                | maven      | com.javiersc.mokoki:mokoki-core                           | 1.0.0 | 1.0.1 |
                | maven      | com.javiersc.either:either-core                           | 2.0.1 | 2.0.2 |
                | maven      | com.javiersc.either:either-core                           | 2.0.1 | 2.0.2 |
                """
                    .trimIndent(),
        )
    }

    @Test
    fun `renovate 6`() {
        renovateCommitTableTest(
            sandbox = "sandbox-renovate-6",
            message =
                """
                | datasource | package                                                   | from  | to    |
                | ---------- | --------------------------------------------------------- | ----- | ----- |
                | maven      | com.javiersc.mokoki:mokoki-core                           | 1.0.0 | 1.0.1 |
                """
                    .trimIndent(),
        )
    }

    @Test
    fun `renovate 7`() {
        renovateCommitTableTest(
            sandbox = "sandbox-renovate-7",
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
                    .trimIndent(),
        )
    }

    @Test
    fun `renovate 8`() {
        renovateCommitTableTest(
            sandbox = "sandbox-renovate-8",
            message =
                """
                | datasource     | package | from  | to  |
                | -------------- | ------- | ----- | --- |
                | gradle-version | gradle  | 7.3.3 | 7.4 |
                """
                    .trimIndent(),
        )
    }

    @Test
    fun `renovate 9`() {
        renovateCommitTableTest(
            sandbox = "sandbox-renovate-9",
            message =
                """

                | datasource | package                                               | from                           | to                             |
                | ---------- | ----------------------------------------------------- | ------------------------------ | ------------------------------ |
                | maven      | com.javiersc.hubdle:com.javiersc.hubdle.gradle.plugin | 0.6.4+2.0.0-dev-17175-SNAPSHOT | 0.6.4+2.0.0-dev-18803-SNAPSHOT |
                """
                    .trimIndent(),
        )
    }

    @Test
    fun `added configuration cache 1`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/sandbox-added-configuration-cache-1")
        val arguments: Array<String> =
            arrayOf(ADD_CHANGELOG_ITEM, "--added", "new added", CONFIGURATION_CACHE)
        buildChangelog(projectDir, *arguments)
        projectDir.shouldHaveTheExpectedChangelog()
        buildChangelog(projectDir, *arguments, NO_BUILD_CACHE)
        val result: BuildResult = buildChangelog(projectDir, *arguments, NO_BUILD_CACHE)
        result.output.shouldContain("Reusing configuration cache.")
        result.task(":$ADD_CHANGELOG_ITEM")?.outcome.shouldBe(TaskOutcome.UP_TO_DATE)
        projectDir.shouldHaveTheExpectedChangelog()
    }

    private fun addChangelogItemTest(sandbox: String, vararg arguments: String) {
        val projectDir: File = xdlSandbox("$BASE_PATH/$sandbox")
        buildChangelog(projectDir, ADD_CHANGELOG_ITEM, *arguments)
        projectDir.shouldHaveTheExpectedChangelog()
    }

    private fun renovateCommitTableTest(sandbox: String, message: String) {
        val projectDir: File = xdlSandbox("$BASE_PATH/$sandbox")
        projectDir.commitAndCheckout(message)
        buildChangelog(projectDir, ADD_CHANGELOG_ITEM, "--renovateCommitTable")
        projectDir.shouldHaveTheExpectedChangelog()
    }

    private fun renovateBodyTest(sandbox: String) {
        val projectDir: File = xdlSandbox("$BASE_PATH/$sandbox")
        val body: String = projectDir.resolve("RENOVATE.txt").readText().trim()
        buildChangelog(projectDir, ADD_CHANGELOG_ITEM, "--renovate", body)
        projectDir.shouldHaveTheExpectedChangelog()
    }
}

private const val BASE_PATH: String = "config/documentation/changelog/add-changelog-item"

private const val ADD_CHANGELOG_ITEM: String = "addChangelogItem"

private const val CONFIGURATION_CACHE: String = "--configuration-cache"

private const val NO_BUILD_CACHE: String = "--no-build-cache"
