package hubdle.declarative.settings

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleSettingsTest {

    @Test
    fun `GIVEN settings WHEN building THEN the feature is enabled and no project is auto included`() {
        build("settings").apply {
            shouldContain(SETTINGS_ENABLED_LOG)
            shouldNotContain(AUTO_INCLUDE_ENABLED_LOG)
            shouldNotContain("Project ':library'")
        }
    }

    @Test
    fun `GIVEN settings disabled WHEN building THEN no feature is enabled`() {
        build("settings-disabled").apply {
            shouldNotContain(SETTINGS_ENABLED_LOG)
            shouldNotContain(AUTO_INCLUDE_ENABLED_LOG)
            shouldNotContain("Project ':library'")
        }
    }

    @Test
    fun `GIVEN auto include WHEN building THEN the projects and builds are included`() {
        build("auto-include").apply {
            shouldContain(SETTINGS_ENABLED_LOG)
            shouldContain(AUTO_INCLUDE_ENABLED_LOG)
            shouldContain("Project ':library'")
            shouldContain("Project ':nested:feature'")
            shouldContain("Project ':manual'")
            shouldContain("Included build ':included-build'")
            shouldContain(lifecycle("hubdle") { "Feature 'hubdle' enabled on ':library'" })
            shouldNotContain("Project ':excluded'")
            shouldNotContain("Included build ':excluded-build'")
            shouldNotContain(":project'")
        }
    }

    @Test
    fun `GIVEN auto include disabled WHEN building THEN no project is included`() {
        build("auto-include-disabled").apply {
            shouldContain(SETTINGS_ENABLED_LOG)
            shouldNotContain(AUTO_INCLUDE_ENABLED_LOG)
            shouldNotContain("Project ':library'")
        }
    }

    @Test
    fun `GIVEN auto include disabled by a Gradle property WHEN building THEN no project is included`() {
        build("auto-include-gradle-property-disabled").apply {
            shouldContain(SETTINGS_ENABLED_LOG)
            shouldNotContain(AUTO_INCLUDE_ENABLED_LOG)
            shouldNotContain("Project ':library'")
        }
    }
}

private const val BASE_PATH: String = "settings"

private val SETTINGS_ENABLED_LOG: String = lifecycle("settings") { "Feature 'settings' enabled" }

private val AUTO_INCLUDE_ENABLED_LOG: String =
    lifecycle("autoInclude") { "Feature 'autoInclude' enabled" }

private fun build(sandbox: String): String {
    val projectDir: File = xdlSandbox("$BASE_PATH/$sandbox")
    return GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            "projects",
            "-Phubdle.logging.enabled=true",
        )
        .output
}
