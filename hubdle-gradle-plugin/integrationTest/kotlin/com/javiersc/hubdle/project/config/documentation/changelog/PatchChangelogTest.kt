package com.javiersc.hubdle.project.config.documentation.changelog

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import kotlin.test.Test

internal class PatchChangelogTest : GradleProjectTest() {

    @Test
    fun `patch 1`() {
        changelogTest("$BASE_PATH/sandbox-patch-1") {
            version = "0.1.1"
            project.evaluate()
            patchChangelogTask.run()
            applyFormatChangelogTask.run()
            testChangelog()
        }
    }

    @Test
    fun `patch 2`() {
        changelogTest("$BASE_PATH/sandbox-patch-2") {
            version = "0.1.1"
            project.evaluate()
            patchChangelogTask.run()
            applyFormatChangelogTask.run()
            testChangelog()
        }
    }

    @Test
    fun `patch 3`() {
        changelogTest("$BASE_PATH/sandbox-patch-3") {
            version = "0.1.1"
            project.evaluate()
            patchChangelogTask.run()
            applyFormatChangelogTask.run()
            testChangelog()
        }
    }

    @Test
    fun `patch 4`() {
        changelogTest("$BASE_PATH/sandbox-patch-4") {
            version = "0.1.1"
            project.evaluate()
            patchChangelogTask.run()
            applyFormatChangelogTask.run()
            testChangelog()
        }
    }

    @Test
    fun `patch 5`() {
        changelogTest("$BASE_PATH/sandbox-patch-5") {
            version = "0.2.0-alpha.46"
            project.evaluate()
            patchChangelogTask.run()
            mergeChangelogTask.run()
            applyFormatChangelogTask.run()
            testChangelog()
        }
    }

    private companion object {
        const val BASE_PATH: String = "config/documentation/changelog/patch-changelog"
    }
}
