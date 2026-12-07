package hubdle.declarative.kotlin.features.sqldelight

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinFeaturesSqlDelightTest {

    @Test
    fun `GIVEN sqlDelight databases WHEN building THEN the databases are generated`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/sqldelight")
        val output: String = build(projectDir, "build")
        output.shouldContain(SQLDELIGHT_ENABLED_LOG)
        output.shouldContain(":generateMainDatabaseInterface")
        projectDir.resolve("$CLASSES/Database.class").isFile.shouldBeTrue()
        projectDir.resolve("$CLASSES/PlayerQueries.class").isFile.shouldBeTrue()
    }

    @Test
    fun `GIVEN sqlDelight disabled WHEN building THEN the plugin is not applied`() {
        val output: String = build(xdlSandbox("$BASE_PATH/sqldelight-disabled"), "tasks", "--all")
        output.shouldNotContain(SQLDELIGHT_ENABLED_LOG)
        output.shouldNotContain("generateSqlDelightInterface")
    }

    @Test
    fun `GIVEN sqlDelight and android library WHEN building THEN the databases are generated`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/sqldelight-android-library")
        val output: String = build(projectDir, "build")
        output.shouldContain(SQLDELIGHT_ENABLED_LOG)
        output.shouldContain(":generateDebugDatabaseInterface")
        projectDir.androidClass("com/kotlin/jvm/db/Database.class").shouldContain("Database")
        projectDir.androidClass("com/kotlin/jvm/db/PlayerQueries.class").shouldContain("Player")
    }
}

private const val BASE_PATH: String = "kotlin/features/sqldelight"

private const val CLASSES: String = "build/classes/kotlin/main/com/kotlin/jvm/db"

private val SQLDELIGHT_ENABLED_LOG: String =
    lifecycle("sqlDelight") { "Feature 'sqlDelight' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output

private fun File.androidClass(path: String): String =
    resolve("build/intermediates")
        .walkTopDown()
        .first { file: File -> file.invariantSeparatorsPath.endsWith(path) }
        .readBytes()
        .toString(Charsets.ISO_8859_1)
