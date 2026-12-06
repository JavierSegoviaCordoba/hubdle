package hubdle.declarative.gradle

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleGradleVersionCatalogsTest {

    @Test
    fun `gradle version catalog 1`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/version-catalogs")
        val repository: File = projectDir.resolve("build/m2")
        build(projectDir, "publishToMavenLocal", "-Dmaven.repo.local=$repository").apply {
            shouldContain(ENABLED_LOG)
            shouldContain(
                lifecycle(NAME) {
                    "Project ':' publishes the version catalog 'gradle/libs.versions.toml'"
                }
            )
        }
        val catalogDir: File = repository.resolve("random/gradle/test/sandbox/9.8.3-alpha.4")
        catalogDir.resolve("sandbox-9.8.3-alpha.4.toml").readText().apply {
            shouldContain("[libraries]")
            shouldContain("com.javiersc.sandbox")
        }
        catalogDir.resolve("sandbox-9.8.3-alpha.4.pom").readText().apply {
            shouldContain("<groupId>random.gradle.test</groupId>")
            shouldContain("<packaging>toml</packaging>")
        }
    }

    @Test
    fun `GIVEN versionCatalogs disabled WHEN building THEN the version catalog plugin is not applied`() {
        build(xdlSandbox("$BASE_PATH/version-catalogs-disabled"), "tasks", "--all").apply {
            shouldNotContain(ENABLED_LOG)
            shouldNotContain("generateCatalogAsToml")
        }
    }
}

private const val BASE_PATH: String = "gradle/version-catalogs"

private const val NAME: String = "versionCatalogs"

private val ENABLED_LOG: String = lifecycle(NAME) { "Feature '$NAME' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
