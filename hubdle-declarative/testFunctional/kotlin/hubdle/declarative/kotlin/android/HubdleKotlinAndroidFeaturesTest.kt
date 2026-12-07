package hubdle.declarative.kotlin.android

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.DataInputStream
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinAndroidFeaturesTest {

    @Test
    fun `GIVEN jvmVersion WHEN building THEN Kotlin and Java target that JVM version`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/jvm-version")
        val output: String = build(projectDir, "assembleDebug")
        output.shouldContain(FEATURES_ENABLED_LOG)
        output.shouldContain(jvmVersionLog("21"))
        projectDir.androidClass(KOTLIN_JVM_CLASS).majorVersion.shouldBe(JAVA_21)
        projectDir.androidClass(JAVA_JVM_CLASS).majorVersion.shouldBe(JAVA_21)
    }

    @Test
    fun `GIVEN android without features WHEN building THEN Kotlin and Java target Java 17`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/jvm-version-default")
        val output: String = build(projectDir, "assembleDebug")
        output.shouldContain(FEATURES_ENABLED_LOG)
        output.shouldContain(jvmVersionLog("17"))
        projectDir.androidClass(KOTLIN_JVM_CLASS).majorVersion.shouldBe(JAVA_17)
        projectDir.androidClass(JAVA_JVM_CLASS).majorVersion.shouldBe(JAVA_17)
    }

    @Test
    fun `GIVEN jvmToolchain WHEN building THEN the toolchain is used instead of jvmVersion`() {
        val output: String =
            GradleBuilder.buildAndFail(
                    xdlGradleVersion,
                    xdlSandbox("$BASE_PATH/jvm-toolchain"),
                    "assembleDebug",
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
    fun `GIVEN features disabled WHEN building THEN the JVM version is not changed`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/features-disabled")
        val output: String = build(projectDir, "assembleDebug")
        output.shouldNotContain(FEATURES_ENABLED_LOG)
        output.shouldNotContain(jvmVersionLog("21"))
        projectDir.androidClass(KOTLIN_JVM_CLASS).majorVersion.shouldNotBe(JAVA_21)
    }

    @Test
    fun `GIVEN build features WHEN building THEN the Android build features use them`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/build-features")
        val output: String = build(projectDir, "assembleDebug")
        output.shouldContain(BUILD_FEATURES_ENABLED_LOG)
        output.shouldContain(buildFeaturesLog(aidl = false, buildConfig = true, resValues = true))
        output.shouldContain(":generateDebugBuildConfig")
        projectDir.androidClass("com/kotlin/android/BuildConfig.class").isFile.shouldBe(true)
    }

    @Test
    fun `GIVEN android library WHEN building THEN the build features are disabled by default`() {
        val output: String = build(xdlSandbox("$BASE_PATH/build-features-default"), "assembleDebug")
        output.shouldContain(buildFeaturesLog(aidl = false, buildConfig = false, resValues = false))
        output.shouldNotContain(":generateDebugBuildConfig")
    }

    @Test
    fun `GIVEN android application WHEN building THEN the build features are enabled by default`() {
        val output: String =
            build(xdlSandbox("$BASE_PATH/build-features-application"), "assembleDebug")
        output.shouldContain(buildFeaturesLog(aidl = true, buildConfig = true, resValues = true))
        output.shouldContain(":generateDebugBuildConfig")
    }
}

private const val BASE_PATH: String = "kotlin/android/features"

private const val LOGGING_ENABLED: String = "-Phubdle.logging.enabled=true"

private const val KOTLIN_JVM_CLASS: String = "com/kotlin/jvm/KotlinJvm.class"

private const val JAVA_JVM_CLASS: String = "com/kotlin/jvm/JavaJvm.class"

private const val JAVA_17: Int = 61

private const val JAVA_21: Int = 65

private val FEATURES_ENABLED_LOG: String =
    lifecycle("features") { "Feature 'features' enabled on ':'" }

private val BUILD_FEATURES_ENABLED_LOG: String =
    lifecycle("buildFeatures") { "Feature 'buildFeatures' enabled on ':'" }

private fun jvmVersionLog(version: String): String =
    lifecycle("features") { "Project ':' targets the JVM version '$version'" }

private fun buildFeaturesLog(aidl: Boolean, buildConfig: Boolean, resValues: Boolean): String =
    lifecycle("buildFeatures") {
        "Project ':' sets the build features aidl=$aidl, buildConfig=$buildConfig, " +
            "compose=false, resValues=$resValues, shaders=false, viewBinding=false"
    }

private fun File.androidClass(path: String): File =
    resolve("build/intermediates").walkTopDown().first { file: File ->
        file.invariantSeparatorsPath.endsWith(path)
    }

private val File.majorVersion: Int
    get() =
        DataInputStream(inputStream()).use { input: DataInputStream ->
            input.readInt()
            input.readUnsignedShort()
            input.readUnsignedShort()
        }

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(xdlGradleVersion, projectDir, *arguments, LOGGING_ENABLED).output
