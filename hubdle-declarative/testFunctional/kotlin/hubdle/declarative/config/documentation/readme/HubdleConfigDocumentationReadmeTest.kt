package hubdle.declarative.config.documentation.readme

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleConfigDocumentationReadmeTest {

    @Test
    fun `GIVEN readme WHEN building THEN it is enabled`() {
        val output: String = build(xdlSandbox("$BASE_PATH/readme"))
        output.shouldContain(DOCUMENTATION_ENABLED_LOG)
        output.shouldContain(README_ENABLED_LOG)
    }

    @Test
    fun `GIVEN readme disabled WHEN building THEN it is not enabled`() {
        val output: String = build(xdlSandbox("$BASE_PATH/readme-disabled"))
        output.shouldContain(DOCUMENTATION_ENABLED_LOG)
        output.shouldNotContain(README_ENABLED_LOG)
    }

    @Test
    fun `GIVEN documentation disabled WHEN building THEN readme is not enabled`() {
        val output: String = build(xdlSandbox("$BASE_PATH/documentation-disabled"))
        output.shouldNotContain(DOCUMENTATION_ENABLED_LOG)
        output.shouldNotContain(README_ENABLED_LOG)
    }
}

private const val BASE_PATH: String = "config/documentation/readme"

private val DOCUMENTATION_ENABLED_LOG: String =
    lifecycle("documentation") { "Feature 'documentation' enabled on ':'" }

private val README_ENABLED_LOG: String = lifecycle("readme") { "Feature 'readme' enabled on ':'" }

private fun build(projectDir: File): String =
    GradleBuilder.build(xdlGradleVersion, projectDir, "help", "-Phubdle.logging.enabled=true")
        .output
