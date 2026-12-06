package hubdle.declarative.config.install.pre.commits

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.file.shouldNotExist
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleConfigInstallPreCommitsTest {

    @Test
    fun `all projects all pre-commits enabled 1`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/all-enabled")
        val output: String = build(projectDir, INSTALL_PRE_COMMIT)
        output.shouldContain(PRE_COMMITS_ENABLED_LOG)
        listOf(
                "installTestsPreCommit",
                "installApplyFormatPreCommit",
                "installAssemblePreCommit",
                "installCheckAnalysisPreCommit",
                "installCheckApiPreCommit",
                "installCheckFormatPreCommit",
                "installDumpApiPreCommit",
                WRITE_FILE_PRE_COMMIT,
            )
            .forEach { task: String -> output.shouldContain(":$task") }
        val preCommitLines: List<String> = projectDir.preCommitLines
        preCommitLines.shouldHaveSize(22)
        preCommitLines.first().shouldBe("#!/bin/bash")
        preCommitLines.gradlewLines.shouldContainExactlyInAnyOrder(
            "./gradlew tests",
            "./gradlew applyFormat",
            "./gradlew assemble",
            "./gradlew checkAnalysis",
            "./gradlew checkApi",
            "./gradlew checkFormat",
            "./gradlew dumpApi",
        )
    }

    @Test
    fun `all projects all pre-commits enabled 1 configuration cache`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/all-enabled")
        build(projectDir, INSTALL_PRE_COMMIT, CONFIGURATION_CACHE)
        projectDir.resolve("build").deleteRecursively()
        build(projectDir, INSTALL_PRE_COMMIT, CONFIGURATION_CACHE)
            .shouldContain("Reusing configuration cache.")
        projectDir.preCommitLines.gradlewLines.shouldContainExactlyInAnyOrder(
            "./gradlew tests",
            "./gradlew applyFormat",
            "./gradlew assemble",
            "./gradlew checkAnalysis",
            "./gradlew checkApi",
            "./gradlew checkFormat",
            "./gradlew dumpApi",
        )
    }

    @Test
    fun `all projects all pre-commits enabled except checkApi 1`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/all-enabled-except-check-api")
        val output: String = build(projectDir, INSTALL_PRE_COMMIT)
        output.shouldNotContain("installCheckApiPreCommit")
        val preCommitLines: List<String> = projectDir.preCommitLines
        preCommitLines.shouldHaveSize(13)
        preCommitLines.first().shouldBe("#!/bin/bash")
        preCommitLines.gradlewLines.shouldContainExactlyInAnyOrder(
            "./gradlew tests",
            "./gradlew applyFormat",
            "./gradlew assemble",
            "./gradlew checkAnalysis",
        )
    }

    @Test
    fun `GIVEN preCommits disabled WHEN building THEN the install tasks are not registered`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/pre-commits-disabled")
        val output: String = build(projectDir, "tasks", "--all")
        output.shouldContain(INSTALL_ENABLED_LOG)
        output.shouldNotContain(PRE_COMMITS_ENABLED_LOG)
        output.shouldNotContain(INSTALL_PRE_COMMIT)
        projectDir.resolve(GIT_PRE_COMMIT).shouldNotExist()
    }

    @Test
    fun `GIVEN install disabled WHEN building THEN the install tasks are not registered`() {
        val output: String = build(xdlSandbox("$BASE_PATH/install-disabled"), "tasks", "--all")
        output.shouldNotContain(INSTALL_ENABLED_LOG)
        output.shouldNotContain(PRE_COMMITS_ENABLED_LOG)
        output.shouldNotContain(INSTALL_PRE_COMMIT)
    }

    @Test
    fun `GIVEN preCommits in a subproject WHEN building THEN it fails`() {
        val output: String =
            GradleBuilder.buildAndFail(xdlGradleVersion, xdlSandbox("$BASE_PATH/not-root"), "tasks")
                .output
        output.shouldContain("Hubdle `install` must be configured only in the root project")
    }
}

private const val BASE_PATH: String = "config/install/pre-commits"

private const val INSTALL_PRE_COMMIT: String = "installPreCommit"

private const val WRITE_FILE_PRE_COMMIT: String = "writeFilePreCommit"

private const val CONFIGURATION_CACHE: String = "--configuration-cache"

private const val GIT_PRE_COMMIT: String = ".git/hooks/pre-commit"

private val INSTALL_ENABLED_LOG: String =
    lifecycle("install") { "Feature 'install' enabled on ':'" }

private val PRE_COMMITS_ENABLED_LOG: String =
    lifecycle("preCommits") { "Feature 'preCommits' enabled on ':'" }

private val File.preCommitLines: List<String>
    get() = resolve(GIT_PRE_COMMIT).readLines()

private val List<String>.gradlewLines: List<String>
    get() = filter { line: String -> line.startsWith("./gradlew") }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
