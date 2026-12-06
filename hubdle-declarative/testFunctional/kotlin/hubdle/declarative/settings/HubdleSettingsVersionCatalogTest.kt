package hubdle.declarative.settings

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

internal class HubdleSettingsVersionCatalogTest {

    @Test
    fun `GIVEN versionCatalog WHEN building THEN the Hubdle and Gradle directory catalogs are registered`() {
        build("version-catalog").apply {
            shouldContain(VERSION_CATALOG_ENABLED_LOG)
            shouldContain("Catalogs: [hubdle, otherLibs]")
            shouldContain("adarshr-test-logger: 1.0.0")
            shouldContain("android: 9.0.0")
        }
    }

    @Test
    fun `GIVEN versionCatalog disabled WHEN building THEN no catalog is registered`() {
        build("version-catalog-disabled").apply {
            shouldNotContain(VERSION_CATALOG_ENABLED_LOG)
            shouldContain("Catalogs: []")
        }
    }
}

private const val NAME: String = "versionCatalog"

private val VERSION_CATALOG_ENABLED_LOG: String = lifecycle(NAME) { "Feature '$NAME' enabled" }

private fun build(sandbox: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            xdlSandbox("settings/$sandbox"),
            "help",
            "-Phubdle.logging.enabled=true",
        )
        .output
