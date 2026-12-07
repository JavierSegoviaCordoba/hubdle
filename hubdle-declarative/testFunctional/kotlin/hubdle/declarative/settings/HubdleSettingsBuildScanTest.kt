package hubdle.declarative.settings

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

internal class HubdleSettingsBuildScanTest {

    @Test
    fun `GIVEN buildScan WHEN building THEN Develocity is applied without publishing always`() {
        build("build-scan").apply {
            shouldContain(BUILD_SCAN_ENABLED_LOG)
            shouldContain(publishAlwaysLog(false))
        }
    }

    @Test
    fun `GIVEN buildScan publishing always WHEN building THEN the scan is published`() {
        build("build-scan-publish-always").apply {
            shouldContain(BUILD_SCAN_ENABLED_LOG)
            shouldContain(publishAlwaysLog(true))
            shouldContain(OFFLINE_PUBLISHING_MESSAGE)
        }
    }

    @Test
    fun `GIVEN buildScan disabled WHEN building THEN Develocity is not configured`() {
        build("build-scan-disabled").apply {
            shouldNotContain(BUILD_SCAN_ENABLED_LOG)
            shouldNotContain(publishAlwaysLog(false))
        }
    }
}

private const val NAME: String = "buildScan"

private const val OFFLINE_PUBLISHING_MESSAGE: String =
    "The build is running offline. A build scan will not be published at this time"

private val BUILD_SCAN_ENABLED_LOG: String = lifecycle(NAME) { "Feature '$NAME' enabled" }

private fun publishAlwaysLog(publishAlways: Boolean): String =
    lifecycle(NAME) { "Build scans are published always: $publishAlways" }

private fun build(sandbox: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            xdlSandbox("settings/$sandbox"),
            "help",
            "--offline",
            "-Phubdle.logging.enabled=true",
        )
        .output
