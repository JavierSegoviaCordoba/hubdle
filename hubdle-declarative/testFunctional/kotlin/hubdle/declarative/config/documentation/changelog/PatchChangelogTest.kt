package hubdle.declarative.config.documentation.changelog

import hubdle.platform.xdlSandbox
import java.io.File
import kotlin.test.Test

internal class PatchChangelogTest {

    @Test
    fun `patch 1`() {
        patchChangelogTest("sandbox-patch-1", PATCH_CHANGELOG)
    }

    @Test
    fun `patch 2`() {
        patchChangelogTest("sandbox-patch-2", PATCH_CHANGELOG)
    }

    @Test
    fun `patch 3`() {
        patchChangelogTest("sandbox-patch-3", PATCH_CHANGELOG)
    }

    @Test
    fun `patch 4`() {
        patchChangelogTest("sandbox-patch-4", PATCH_CHANGELOG)
    }

    @Test
    fun `patch 5`() {
        patchChangelogTest("sandbox-patch-5", PATCH_CHANGELOG, MERGE_CHANGELOG)
    }

    @Test
    fun `patch with the pom scm url`() {
        patchChangelogTest("sandbox-patch-pom-scm-url", PATCH_CHANGELOG)
    }

    private fun patchChangelogTest(sandbox: String, vararg tasks: String) {
        val projectDir: File = xdlSandbox("$BASE_PATH/$sandbox")
        buildChangelog(projectDir, *tasks)
        projectDir.shouldHaveTheExpectedChangelog()
    }
}

private const val BASE_PATH: String = "config/documentation/changelog/patch-changelog"

private const val PATCH_CHANGELOG: String = "patchChangelog"

private const val MERGE_CHANGELOG: String = "mergeChangelog"
