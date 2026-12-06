package hubdle.declarative.config.documentation.site

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.file.shouldBeADirectory
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.file.shouldHaveSameStructureAndContentAs
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleConfigDocumentationSiteTest {

    @Test
    fun `site docs snapshot 1`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/snapshot-1")
        build(projectDir, BUILD_SITE).shouldContain(SITE_ENABLED_LOG)
        projectDir.resolve(".docs.expect") shouldHaveSameStructureAndContentAs
            projectDir.resolve("build/.docs")
        projectDir.resolve("build/docs").shouldBeADirectory()
        val siteDir: File = projectDir.resolve("build/docs/_site")
        siteDir.resolve("index.html").shouldBeAFile()
        siteDir.resolve("api/snapshot/index.html").shouldBeAFile()
    }

    @Test
    fun `GIVEN site disabled WHEN building THEN the site tasks are not registered`() {
        val output: String = build(xdlSandbox("$BASE_PATH/site-disabled"), "tasks", "--all")
        output.shouldContain(DOCUMENTATION_ENABLED_LOG)
        output.shouldNotContain(SITE_ENABLED_LOG)
        output.shouldNotContain(BUILD_SITE)
        output.shouldNotContain("mkdocs")
    }

    @Test
    fun `GIVEN documentation disabled WHEN building THEN the site tasks are not registered`() {
        val output: String =
            build(xdlSandbox("$BASE_PATH/documentation-disabled"), "tasks", "--all")
        output.shouldNotContain(DOCUMENTATION_ENABLED_LOG)
        output.shouldNotContain(SITE_ENABLED_LOG)
        output.shouldNotContain(BUILD_SITE)
    }

    @Test
    fun `GIVEN site in a subproject WHEN building THEN it fails`() {
        val output: String =
            GradleBuilder.buildAndFail(xdlGradleVersion, xdlSandbox("$BASE_PATH/not-root"), "tasks")
                .output
        output.shouldContain(
            "`site` can be only used in the root project, and it is being applied in `:library`"
        )
    }
}

private const val BASE_PATH: String = "config/documentation/site"

private const val BUILD_SITE: String = "buildSite"

private val DOCUMENTATION_ENABLED_LOG: String =
    lifecycle("documentation") { "Feature 'documentation' enabled on ':'" }

private val SITE_ENABLED_LOG: String = lifecycle("site") { "Feature 'site' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
