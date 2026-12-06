package hubdle.declarative.config.documentation.changelog

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.xdlGradleVersion
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotBeBlank
import java.io.File
import java.time.LocalDate
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.lib.Config
import org.eclipse.jgit.lib.GpgConfig
import org.gradle.testkit.runner.BuildResult

internal fun buildChangelog(projectDir: File, vararg arguments: String): BuildResult =
    GradleBuilder.build(xdlGradleVersion, projectDir, *arguments)

internal fun File.shouldHaveTheExpectedChangelog() {
    val changelog: String = resolve("CHANGELOG.md").readText()
    val expectedChangelog: String =
        resolve("CHANGELOG_EXPECT.md")
            .readText()
            .replace("{{ PLACEHOLDER_DATE }}", LocalDate.now().toString())
    changelog.shouldNotBeBlank()
    expectedChangelog.shouldNotBeBlank()
    changelog.shouldBe(expectedChangelog)
}

internal fun File.commitAndCheckout(message: String) {
    Git.init().setDirectory(this).call().use { git: Git ->
        git.add().addFilepattern(".").call()
        git.commit().setSign(false).setGpgConfig(GpgConfig(Config())).setMessage(message).call()
        git.checkout().setCreateBranch(true).setName("sandbox/hubdle").call()
    }
}
