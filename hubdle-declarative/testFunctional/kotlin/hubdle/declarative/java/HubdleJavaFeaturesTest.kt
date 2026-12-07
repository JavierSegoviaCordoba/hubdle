package hubdle.declarative.java

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.DataInputStream
import java.io.File
import kotlin.test.Test

internal class HubdleJavaFeaturesTest {

    @Test
    fun `GIVEN jvmVersion WHEN building THEN Java targets that JVM version`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/jvm-version")
        val output: String = build(projectDir, "build")
        output.shouldContain(FEATURES_ENABLED_LOG)
        output.shouldContain(jvmVersionLog("21"))
        projectDir.greetingClass.majorVersion.shouldBe(JAVA_21)
    }

    @Test
    fun `GIVEN java without features WHEN building THEN Java targets Java 17`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/jvm-version-default")
        val output: String = build(projectDir, "build")
        output.shouldContain(FEATURES_ENABLED_LOG)
        output.shouldContain(jvmVersionLog("17"))
        projectDir.greetingClass.majorVersion.shouldBe(JAVA_17)
    }

    @Test
    fun `GIVEN jvmToolchain WHEN building THEN the toolchain is used instead of jvmVersion`() {
        val output: String =
            GradleBuilder.buildAndFail(
                    xdlGradleVersion,
                    xdlSandbox("$BASE_PATH/jvm-toolchain"),
                    "build",
                    LOGGING_ENABLED,
                )
                .output
        output.shouldContain(lifecycle("jvmToolchain") { "Project ':' uses the JVM toolchain '8'" })
        output.shouldNotContain(jvmVersionLog("21"))
        output.shouldContain("languageVersion=8")
        output.shouldContain("vendor matching('hubdle-missing-vendor')")
        output.shouldContain("implementation=J9")
    }

    @Test
    fun `GIVEN jvmToolchain disabled WHEN building THEN jvmVersion is used`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/jvm-toolchain-disabled")
        build(projectDir, "build").shouldContain(jvmVersionLog("21"))
        projectDir.greetingClass.majorVersion.shouldBe(JAVA_21)
    }

    @Test
    fun `GIVEN features disabled WHEN building THEN the JVM version is not changed`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/features-disabled")
        val output: String = build(projectDir, "build")
        output.shouldNotContain(FEATURES_ENABLED_LOG)
        output.shouldNotContain(jvmVersionLog("21"))
        val currentMajorVersion: Int = Runtime.version().feature() + CLASS_FILE_VERSION_OFFSET
        projectDir.greetingClass.majorVersion.shouldBe(currentMajorVersion)
    }
}

private const val BASE_PATH: String = "java/features"

private const val LOGGING_ENABLED: String = "-Phubdle.logging.enabled=true"

private const val CLASS_FILE_VERSION_OFFSET: Int = 44

private const val JAVA_17: Int = 61

private const val JAVA_21: Int = 65

private val FEATURES_ENABLED_LOG: String =
    lifecycle("features") { "Feature 'features' enabled on ':'" }

private fun jvmVersionLog(version: String): String =
    lifecycle("features") { "Project ':' targets the JVM version '$version'" }

private val File.greetingClass: File
    get() = resolve("build/classes/java/main/com/java/Greeting.class")

private val File.majorVersion: Int
    get() =
        DataInputStream(inputStream()).use { input: DataInputStream ->
            input.readInt()
            input.readUnsignedShort()
            input.readUnsignedShort()
        }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(xdlGradleVersion, projectDir, *arguments, LOGGING_ENABLED).output
