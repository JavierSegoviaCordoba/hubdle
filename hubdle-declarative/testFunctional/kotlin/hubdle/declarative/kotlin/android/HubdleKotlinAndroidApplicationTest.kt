package hubdle.declarative.kotlin.android

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class HubdleKotlinAndroidApplicationTest {

    @Test
    fun `GIVEN android application WHEN building THEN the sources and resources are compiled and tested`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/application")
        build(projectDir, "testDebugUnitTest", "assembleDebug").apply {
            shouldContain(ANDROID_ENABLED_LOG)
            shouldContain(APPLICATION_ENABLED_LOG)
        }
        projectDir
            .resolve(
                "build/test-results/testDebugUnitTest/" +
                    "TEST-com.kotlin.android.KotlinAndroidApplicationTest.xml"
            )
            .shouldBeAFile()
        projectDir.resolve("build/outputs/apk/debug/application-debug.apk").shouldBeAFile()
        projectDir.mergedManifest().apply {
            shouldContain("""package="com.kotlin.application"""")
            shouldContain("""android:versionCode="1"""")
            shouldContain("""android:versionName="0.1.0"""")
            shouldContain("""android:minSdkVersion="23"""")
        }
    }

    @Test
    fun `GIVEN android application dependencies WHEN building THEN they are added to the source sets`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/application-dependencies")
        dependencies(projectDir, "implementation")
            .shouldContain(dependency("application-implementation"))
        dependencies(projectDir, "compileOnly")
            .shouldContain(dependency("application-compile-only"))
        dependencies(projectDir, "runtimeOnly")
            .shouldContain(dependency("application-runtime-only"))
        dependencies(projectDir, "testImplementation").apply {
            shouldContain(dependency("application-test"))
            shouldContain("org.jetbrains.kotlin:kotlin-test-junit (n)")
        }
    }

    @Test
    fun `GIVEN applicationId, versionCode and versionName WHEN assembling THEN the apk uses them`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/application-custom")
        build(projectDir, "assembleDebug")
        projectDir.mergedManifest().apply {
            shouldContain("""package="com.example.custom.app"""")
            shouldContain("""android:versionCode="7"""")
            shouldContain("""android:versionName="1.2.3"""")
            shouldContain("""android:minSdkVersion="26"""")
        }
    }

    @Test
    fun `GIVEN android application with publishing WHEN building THEN it is not published`() {
        build(xdlSandbox("$BASE_PATH/application-publishing"), "tasks", "--all").apply {
            shouldContain(APPLICATION_ENABLED_LOG)
            shouldNotContain("publishToMavenLocal")
        }
    }

    @Test
    fun `GIVEN android application disabled WHEN building THEN the android application plugin is not applied`() {
        build(xdlSandbox("$BASE_PATH/application-disabled"), "tasks", "--all").apply {
            shouldContain(ANDROID_ENABLED_LOG)
            shouldNotContain(APPLICATION_ENABLED_LOG)
            shouldNotContain("assembleDebug")
        }
    }
}

private const val BASE_PATH: String = "kotlin/android/application"

private val ANDROID_ENABLED_LOG: String =
    lifecycle("android") { "Feature 'android' enabled on ':'" }

private val APPLICATION_ENABLED_LOG: String =
    lifecycle("application") { "Feature 'application' enabled on ':'" }

private fun File.mergedManifest(): String =
    resolve("build/intermediates/merged_manifest/debug")
        .walkTopDown()
        .first { file: File -> file.name == "AndroidManifest.xml" }
        .readText()

private fun dependency(name: String): String = "org.example:$name:1.0.0 (n)"

private fun dependencies(projectDir: File, configuration: String): String =
    build(projectDir, "dependencies", "--configuration", configuration)

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(
            xdlGradleVersion,
            projectDir,
            *arguments,
            "-Phubdle.logging.enabled=true",
        )
        .output
