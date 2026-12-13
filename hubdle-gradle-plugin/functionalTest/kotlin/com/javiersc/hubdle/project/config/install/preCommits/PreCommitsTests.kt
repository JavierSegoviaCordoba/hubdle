package com.javiersc.hubdle.project.config.install.preCommits

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.collections.shouldContain
import kotlin.test.Test
import org.gradle.testkit.runner.GradleRunner

class PreCommitsTests : GradleTestKitTest() {

    private val basePath = "config/install/pre-commits"

    @Test
    fun `all projects all pre-commits enabled 1 configuration cache`() {
        gradleTestKitTest("$basePath/enabled-configuration-cache-1") {
            withArgumentsFromTXT()
            build()
            preCommitFileLines.shouldContain("./gradlew tests")
            preCommitFileLines.shouldContain("./gradlew applyFormat")
            preCommitFileLines.shouldContain("./gradlew assemble")
            preCommitFileLines.shouldContain("./gradlew checkAnalysis")
            preCommitFileLines.shouldContain("./gradlew checkKotlinAbi")
            cleanBuildDirectory()
            testConfigurationCache()
        }
    }

    private val GradleRunner.preCommitFileLines: List<String>
        get() = projectDir.resolve(".git/hooks/pre-commit").readLines()
}
