package hubdle.declarative.kotlin.jvm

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

internal class HubdleKotlinJvmFeaturesTest {

    @Test
    fun `GIVEN jvmVersion WHEN building THEN Kotlin and Java target that JVM version`() {
        val projectDir: File = xdlSandbox("kotlin/jvm/features/jvm-version")
        val output: String = build(projectDir, "build")
        output.shouldContain(FEATURES_ENABLED_LOG)
        output.shouldContain(jvmVersionLog("21"))
        projectDir.kotlinJvmClass.majorVersion.shouldBe(JAVA_21)
        projectDir.javaJvmClass.majorVersion.shouldBe(JAVA_21)
    }

    @Test
    fun `GIVEN jvm without features WHEN building THEN Kotlin and Java target Java 17`() {
        val projectDir: File = xdlSandbox("kotlin/jvm/features/jvm-version-default")
        val output: String = build(projectDir, "build")
        output.shouldContain(FEATURES_ENABLED_LOG)
        output.shouldContain(jvmVersionLog("17"))
        projectDir.kotlinJvmClass.majorVersion.shouldBe(JAVA_17)
        projectDir.javaJvmClass.majorVersion.shouldBe(JAVA_17)
    }

    @Test
    fun `GIVEN jvmToolchain WHEN building THEN the toolchain is used instead of jvmVersion`() {
        val output: String =
            GradleBuilder.buildAndFail(
                    xdlGradleVersion,
                    xdlSandbox("kotlin/jvm/features/jvm-toolchain"),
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
        val projectDir: File = xdlSandbox("kotlin/jvm/features/jvm-toolchain-disabled")
        build(projectDir, "build").shouldContain(jvmVersionLog("21"))
        projectDir.kotlinJvmClass.majorVersion.shouldBe(JAVA_21)
        projectDir.javaJvmClass.majorVersion.shouldBe(JAVA_21)
    }

    @Test
    fun `GIVEN features disabled WHEN building THEN the JVM version is not changed`() {
        val projectDir: File = xdlSandbox("kotlin/jvm/features/features-disabled")
        val output: String = build(projectDir, "build")
        output.shouldNotContain(FEATURES_ENABLED_LOG)
        output.shouldNotContain(jvmVersionLog("21"))
        val currentMajorVersion: Int = Runtime.version().feature() + CLASS_FILE_VERSION_OFFSET
        projectDir.kotlinJvmClass.majorVersion.shouldBe(currentMajorVersion)
        projectDir.javaJvmClass.majorVersion.shouldBe(currentMajorVersion)
    }
}

private const val LOGGING_ENABLED: String = "-Phubdle.logging.enabled=true"

private const val CLASS_FILE_VERSION_OFFSET: Int = 44

private const val JAVA_17: Int = 61

private const val JAVA_21: Int = 65

private val FEATURES_ENABLED_LOG: String =
    lifecycle("features") { "Feature 'features' enabled on ':'" }

private fun jvmVersionLog(version: String): String =
    lifecycle("features") { "Project ':' targets the JVM version '$version'" }

private val File.kotlinJvmClass: File
    get() = resolve("build/classes/kotlin/main/com/kotlin/jvm/KotlinJvm.class")

private val File.javaJvmClass: File
    get() = resolve("build/classes/java/main/com/kotlin/jvm/JavaJvm.class")

private val File.majorVersion: Int
    get() =
        DataInputStream(inputStream()).use { input: DataInputStream ->
            input.readInt()
            input.readUnsignedShort()
            input.readUnsignedShort()
        }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(xdlGradleVersion, projectDir, *arguments, LOGGING_ENABLED).output
