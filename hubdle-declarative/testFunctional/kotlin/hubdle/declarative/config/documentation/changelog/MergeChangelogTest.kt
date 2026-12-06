package hubdle.declarative.config.documentation.changelog

import hubdle.platform.xdlSandbox
import java.io.File
import kotlin.test.Test

internal class MergeChangelogTest {

    @Test
    fun `merge 1`() {
        mergeChangelogTest("sandbox-merge-1", PATCH_CHANGELOG, MERGE_CHANGELOG)
    }

    @Test
    fun `merge 2`() {
        mergeChangelogTest("sandbox-merge-2", MERGE_CHANGELOG)
    }

    @Test
    fun `merge 3`() {
        mergeChangelogTest("sandbox-merge-3", MERGE_CHANGELOG)
    }

    @Test
    fun `merge 4`() {
        mergeChangelogTest("sandbox-merge-4", MERGE_CHANGELOG)
    }

    @Test
    fun `merge 5`() {
        mergeChangelogTest("sandbox-merge-5", MERGE_CHANGELOG)
    }

    @Test
    fun `merge 6`() {
        mergeChangelogTest("sandbox-merge-6", PATCH_CHANGELOG, MERGE_CHANGELOG)
    }

    private fun mergeChangelogTest(sandbox: String, vararg tasks: String) {
        val projectDir: File = xdlSandbox("$BASE_PATH/$sandbox")
        buildChangelog(projectDir, *tasks)
        projectDir.shouldHaveTheExpectedChangelog()
    }
}

private const val BASE_PATH: String = "config/documentation/changelog/merge-changelog"

private const val PATCH_CHANGELOG: String = "patchChangelog"

private const val MERGE_CHANGELOG: String = "mergeChangelog"
