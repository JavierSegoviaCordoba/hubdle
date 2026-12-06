package hubdle.declarative.config.documentation.api

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleConfigDocumentationApiTest {

    @Test
    fun `GIVEN api WHEN generating the docs THEN Dokka includes the module docs`() {
        val projectDir: File = xdlSandbox("config/documentation/api/api")
        val output: String = build(projectDir, "dokkaGenerate")
        output.shouldContain(DOCUMENTATION_ENABLED_LOG)
        output.shouldContain(API_ENABLED_LOG)
        val index: File = projectDir.resolve("build/dokka/html/index.html")
        index.shouldBeAFile()
        index.readText().shouldContain("The api module is documented by Hubdle.")
        projectDir.resolve("build/dokka/html/api/com.kotlin.jvm/-api/index.html").shouldBeAFile()
    }

    @Test
    fun `GIVEN api disabled WHEN building THEN Dokka is not applied`() {
        val output: String =
            build(xdlSandbox("config/documentation/api/api-disabled"), "tasks", "--all")
        output.shouldContain(DOCUMENTATION_ENABLED_LOG)
        output.shouldNotContain(API_ENABLED_LOG)
        output.shouldNotContain("dokka")
    }

    @Test
    fun `GIVEN documentation disabled WHEN building THEN Dokka is not applied`() {
        val output: String =
            build(xdlSandbox("config/documentation/api/documentation-disabled"), "tasks", "--all")
        output.shouldContain(CONFIG_ENABLED_LOG)
        output.shouldNotContain(DOCUMENTATION_ENABLED_LOG)
        output.shouldNotContain(API_ENABLED_LOG)
        output.shouldNotContain("dokka")
    }
}

private val CONFIG_ENABLED_LOG: String = lifecycle("config") { "Feature 'config' enabled on ':'" }

private val DOCUMENTATION_ENABLED_LOG: String =
    lifecycle("documentation") { "Feature 'documentation' enabled on ':'" }

private val API_ENABLED_LOG: String = lifecycle("api") { "Feature 'api' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
