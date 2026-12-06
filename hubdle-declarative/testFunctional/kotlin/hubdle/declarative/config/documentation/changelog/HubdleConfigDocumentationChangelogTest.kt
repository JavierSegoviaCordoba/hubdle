package hubdle.declarative.config.documentation.changelog

import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlSandbox
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleConfigDocumentationChangelogTest {

    @Test
    fun `GIVEN changelog WHEN generating the HTML THEN it has the current version`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/generate-changelog-html")
        buildChangelog(projectDir, "generateChangelogHtml", LOGGING_ENABLED)
            .output
            .shouldContain(CHANGELOG_ENABLED_LOG)
        val html: File = projectDir.resolve("build/generated/changelog/CHANGELOG.html")
        html.shouldBeAFile()
        html.readText().shouldContain("Fixed")
        html.readText().shouldContain("A fixed bug")
    }

    @Test
    fun `GIVEN changelog disabled WHEN building THEN the changelog plugin is not applied`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/changelog-disabled")
        val output: String = buildChangelog(projectDir, "tasks", "--all", LOGGING_ENABLED).output
        output.shouldContain(
            lifecycle("documentation") { "Feature 'documentation' enabled on ':'" }
        )
        output.shouldNotContain(CHANGELOG_ENABLED_LOG)
        output.shouldNotContain("patchChangelog")
        output.shouldNotContain("addChangelogItem")
    }
}

private const val BASE_PATH: String = "config/documentation/changelog"

private const val LOGGING_ENABLED: String = "-Phubdle.logging.enabled=true"

private val CHANGELOG_ENABLED_LOG: String =
    lifecycle("changelog") { "Feature 'changelog' enabled on ':'" }
