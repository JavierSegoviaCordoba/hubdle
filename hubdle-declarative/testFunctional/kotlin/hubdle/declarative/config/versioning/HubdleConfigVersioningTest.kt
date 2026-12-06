package hubdle.declarative.config.versioning

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldContainInOrder
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleConfigVersioningTest {

    @Test
    fun `GIVEN semver with the tag prefix v WHEN building THEN the version has the tag prefix v`() {
        build("config/versioning/semver")
            .shouldContainInOrder(
                VERSIONING_ENABLED_LOG,
                SEMVER_ENABLED_LOG,
                lifecycle("semver") { "Project ':' has set the tag prefix to 'v'" },
                "semver for versioning-semver-project: v1.0.0",
            )
    }

    @Test
    fun `GIVEN semver AND the semver tag prefix property WHEN building THEN the version has the tag prefix of the property`() {
        build("config/versioning/semver-tag-prefix-property")
            .shouldContainInOrder(
                lifecycle("semver") { "Project ':' has set the tag prefix to 'v'" },
                "semver for semver-tag-prefix-property: v1.0.0",
            )
    }

    @Test
    fun `GIVEN versioning disabled WHEN building THEN semver is not applied`() {
        val output: String = build("config/versioning/versioning-disabled")
        output.shouldContain(CONFIG_ENABLED_LOG)
        output.shouldNotContain(VERSIONING_ENABLED_LOG)
        output.shouldNotContain(SEMVER_ENABLED_LOG)
        output.shouldNotContain("semver for")
    }

    @Test
    fun `GIVEN semver disabled WHEN building THEN semver is not applied`() {
        val output: String = build("config/versioning/semver-disabled")
        output.shouldContain(VERSIONING_ENABLED_LOG)
        output.shouldNotContain(SEMVER_ENABLED_LOG)
        output.shouldNotContain("semver for")
    }
}

private val CONFIG_ENABLED_LOG: String = lifecycle("config") { "Feature 'config' enabled on ':'" }

private val VERSIONING_ENABLED_LOG: String =
    lifecycle("versioning") { "Feature 'versioning' enabled on ':'" }

private val SEMVER_ENABLED_LOG: String = lifecycle("semver") { "Feature 'semver' enabled on ':'" }

private fun build(sandboxPath: String): String {
    val projectDir: File = xdlSandbox(sandboxPath)
    xdlSandbox("config/versioning/_git").copyRecursively(projectDir.resolve(".git"))
    return GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            "assemble",
            "-Phubdle.logging.enabled=true",
        )
        .output
}
