package com.javiersc.hubdle.project.config.documentation.changelog

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import kotlin.test.Test

internal class MergeChangelogTest : GradleProjectTest() {

    @Test
    fun `merge 1`() {
        changelogTest("$BASE_PATH/sandbox-merge-1") {
            version = "0.1.0"
            project.evaluate()
            patchChangelogTask.run()
            mergeChangelogTask.run()
            applyFormatChangelogTask.run()
            testChangelog()
        }
    }

    @Test
    fun `merge 2`() {
        changelogTest("$BASE_PATH/sandbox-merge-2") {
            project.evaluate()
            mergeChangelogTask.run()
            applyFormatChangelogTask.run()
            testChangelog()
        }
    }

    @Test
    fun `merge 3`() {
        changelogTest("$BASE_PATH/sandbox-merge-3") {
            project.evaluate()
            mergeChangelogTask.run()
            applyFormatChangelogTask.run()
            testChangelog()
        }
    }

    @Test
    fun `merge 4`() {
        changelogTest("$BASE_PATH/sandbox-merge-4") {
            project.evaluate()
            mergeChangelogTask.run()
            applyFormatChangelogTask.run()
            testChangelog()
        }
    }

    @Test
    fun `merge 5`() {
        changelogTest("$BASE_PATH/sandbox-merge-5") {
            project.evaluate()
            mergeChangelogTask.run()
            applyFormatChangelogTask.run()
            testChangelog()
        }
    }

    @Test
    fun `merge 6`() {
        changelogTest("$BASE_PATH/sandbox-merge-6") {
            version = "0.5.0"
            project.evaluate()
            patchChangelogTask.run()
            mergeChangelogTask.run()
            applyFormatChangelogTask.run()
            testChangelog()
        }
    }

    private companion object {
        const val BASE_PATH: String = "config/documentation/changelog/merge-changelog"
    }
}
