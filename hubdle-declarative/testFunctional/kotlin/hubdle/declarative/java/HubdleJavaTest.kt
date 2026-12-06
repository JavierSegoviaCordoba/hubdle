package hubdle.declarative.java

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import kotlin.test.Test

internal class HubdleJavaTest {

    @Test
    fun `GIVEN java WHEN building THEN the Hubdle source sets are compiled`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/java")
        build(projectDir, "build").shouldContain(ENABLED_LOG)
        projectDir.resolve("build/classes/java/main/com/java/Greeting.class").shouldBeAFile()
        projectDir.resolve("build/resources/main/greeting.txt").shouldBeAFile()
    }

    @Test
    fun `GIVEN java and a Gradle plugin WHEN building THEN the plugin is built with Java`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/java-gradle-plugin")
        build(projectDir, "build").shouldContain(ENABLED_LOG)
        ZipFile(projectDir.resolve("build/libs/java-gradle-plugin.jar")).use { jar: ZipFile ->
            val entries: List<String> = jar.entries().toList().map(ZipEntry::getName)
            entries.shouldContain("com/java/SandboxPlugin.class")
            entries.shouldContain("META-INF/gradle-plugins/com.java.sandbox.properties")
        }
    }

    @Test
    fun `GIVEN java disabled WHEN building THEN the Java plugin is not applied`() {
        build(xdlSandbox("$BASE_PATH/java-disabled"), "tasks", "--all").apply {
            shouldNotContain(ENABLED_LOG)
            shouldNotContain("compileJava")
        }
    }
}

private const val BASE_PATH: String = "java"

private const val NAME: String = "java"

private val ENABLED_LOG: String = lifecycle(NAME) { "Feature '$NAME' enabled on ':'" }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
