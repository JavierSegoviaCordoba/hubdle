package hubdle.declarative.config.publishing.signing

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleConfigPublishingSigningTest {

    @Test
    fun `publish maven-local 1`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/signing")
        val output: String = dryRun(projectDir, "publishToMavenLocal")
        output.shouldContain(SIGNING_ENABLED_LOG)
        output.shouldContain(":publishToMavenLocal SKIPPED")
        output.shouldNotContain(SIGN_MAVEN_PUBLICATION)
    }

    @Test
    fun `publish maven-local-build-test 1`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/signing")
        val output: String = dryRun(projectDir, "publishToMavenLocalBuildTest")
        output.shouldContain(":publishAllPublicationsToMavenLocalBuildTestRepository SKIPPED")
        output.shouldNotContain(SIGN_MAVEN_PUBLICATION)
    }

    @Test
    fun `publish maven-local-random 1`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/signing")
        val output: String =
            dryRun(projectDir, "publishAllPublicationsToMavenLocalRandomRepository")
        val sign: Int = output.indexOf("$SIGN_MAVEN_PUBLICATION SKIPPED")
        val publish: Int =
            output.indexOf(":publishMavenPublicationToMavenLocalRandomRepository SKIPPED")
        sign.shouldBeGreaterThan(-1)
        publish.shouldBeGreaterThan(sign)
    }

    @Test
    fun `GIVEN shouldSign WHEN publishing to Maven local THEN the publication is signed`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/signing-should-sign")
        dryRun(projectDir, "publishToMavenLocal").shouldContain("$SIGN_MAVEN_PUBLICATION SKIPPED")
    }

    @Test
    fun `GIVEN signing disabled WHEN publishing THEN the publication is not signed`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/signing-disabled")
        val output: String =
            dryRun(projectDir, "publishAllPublicationsToMavenLocalRandomRepository")
        output.shouldNotContain(SIGNING_ENABLED_LOG)
        output.shouldNotContain(SIGN_MAVEN_PUBLICATION)
    }
}

private const val BASE_PATH: String = "config/publishing/signing"

private const val SIGN_MAVEN_PUBLICATION: String = ":signMavenPublication"

private val SIGNING_ENABLED_LOG: String =
    lifecycle("signing") { "Feature 'signing' enabled on ':'" }

private fun dryRun(projectDir: File, task: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            task,
            "--dry-run",
            "-Phubdle.logging.enabled=true",
        )
        .output
