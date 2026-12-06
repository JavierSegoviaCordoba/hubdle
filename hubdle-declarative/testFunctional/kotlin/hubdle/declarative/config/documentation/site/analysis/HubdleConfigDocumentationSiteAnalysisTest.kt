package hubdle.declarative.config.documentation.site.analysis

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleConfigDocumentationSiteAnalysisTest {

    @Test
    fun `site with analysis`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/analysis")
        build(projectDir, PRE_BUILD_SITE).shouldNotContain(ANALYSIS_ENABLED_LOG)
        projectDir.mkdocsLines.shouldContainAll(
            ANALYSIS_NAV,
            """    - Qodana: https://qodana.cloud/projects/AxaDsdd" target="_blank""",
            """    - Sonar: https://sonarcloud.io/project/overview?id=sandbox-project" target="_blank""",
        )
    }

    @Test
    fun `site with the sonar project key`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/analysis-sonar-dsl")
        build(projectDir, PRE_BUILD_SITE)
        projectDir.mkdocsLines.shouldContainAll(
            ANALYSIS_NAV,
            """    - Sonar: https://sonarcloud.io/project/overview?id=sonar-dsl-project" target="_blank""",
        )
    }

    @Test
    fun `site with custom analysis`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/analysis-custom")
        build(projectDir, PRE_BUILD_SITE).shouldContain(ANALYSIS_ENABLED_LOG)
        val mkdocsLines: List<String> = projectDir.mkdocsLines
        mkdocsLines.shouldContainAll(
            ANALYSIS_NAV,
            """    - Qodana: https://qodana.cloud/projects/QodanaKey" target="_blank""",
        )
        mkdocsLines.shouldNotContain(
            """    - Sonar: https://sonarcloud.io/project/overview?id=sandbox-project" target="_blank"""
        )
    }

    @Test
    fun `site without analysis`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/analysis-tools-disabled")
        build(projectDir, PRE_BUILD_SITE).shouldContain(ANALYSIS_ENABLED_LOG)
        projectDir.mkdocsLines.shouldNotContain(ANALYSIS_NAV)
    }

    @Test
    fun `GIVEN analysis disabled WHEN building the site THEN the analysis is not added`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/analysis-disabled")
        build(projectDir, PRE_BUILD_SITE).shouldNotContain(ANALYSIS_ENABLED_LOG)
        projectDir.mkdocsLines.shouldNotContain(ANALYSIS_NAV)
    }
}

private const val BASE_PATH: String = "config/documentation/site/analysis"

private const val PRE_BUILD_SITE: String = "preBuildSite"

private const val ANALYSIS_NAV: String = "  - Analysis:"

private val ANALYSIS_ENABLED_LOG: String =
    lifecycle("analysis") { "Feature 'analysis' enabled on ':'" }

private val File.mkdocsLines: List<String>
    get() = resolve("build/.docs/mkdocs.yml").readLines()

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
