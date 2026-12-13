package com.javiersc.hubdle.project.config

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

internal class VersioningTest : GradleTestKitTest() {

    @Test
    fun `given a project with semver enabled when it builds then tag prefix is v`() {
        gradleTestKitTest("config/versioning/semver") {
            projectDir.resolve("_git").renameTo(projectDir.resolve(".git"))
            gradlew("assemble", "--no-scan").output.apply {
                shouldContain("semver for versioning-semver-project: v1.0.0")
            }
        }
    }

    @Test
    fun `given a project with calver enabled when it builds then the version is calver and semver is not applied`() {
        gradleTestKitTest("config/versioning/calver") {
            projectDir.resolve("_git").renameTo(projectDir.resolve(".git"))
            gradlew("printCalver", "tasks", "--all", "--no-scan").output.apply {
                shouldContain("calver for versioning-calver-project: v2026.12.0")
                shouldContain("createCalverTag")
                shouldNotContain("createSemverTag")
            }
        }
    }
}
