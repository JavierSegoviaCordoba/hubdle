package hubdle.declarative.kotlin.multiplatform

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import kotlin.test.Test

internal class HubdleKotlinMultiplatformAndroidTest {

    @Test
    fun `GIVEN android, jvm and jvmAndAndroid WHEN testing THEN the shared sources are tested on both`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/android")
        build(projectDir, "jvmTest", "testAndroidHostTest").apply {
            shouldContain(ANDROID_ENABLED_LOG)
            shouldContain(JVM_AND_ANDROID_ENABLED_LOG)
        }
        for (name: String in listOf("KotlinMultiplatformTest", "KotlinJvmAndAndroidTest")) {
            projectDir.resolve(testResult("jvmTest", name)).shouldBeAFile()
        }
        for (name: String in
            listOf("KotlinMultiplatformTest", "KotlinJvmAndAndroidTest", "KotlinAndroidTest")) {
            projectDir.resolve(testResult("testAndroidHostTest", name)).shouldBeAFile()
        }
    }

    @Test
    fun `GIVEN android dependencies WHEN building THEN they are added to the android source sets`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/android-dependencies")
        dependencies(projectDir, "androidMainApi").shouldContain(dependency("android-api"))
        dependencies(projectDir, "androidMainImplementation")
            .shouldContain(dependency("android-implementation"))
        dependencies(projectDir, "androidMainCompileOnly")
            .shouldContain(dependency("android-compile-only"))
        dependencies(projectDir, "androidMainRuntimeOnly")
            .shouldContain(dependency("android-runtime-only"))
        dependencies(projectDir, "androidHostTestImplementation").apply {
            shouldContain(dependency("android-test"))
            shouldContain("org.jetbrains.kotlin:kotlin-test-junit (n)")
        }
    }

    @Test
    fun `publish normal 1`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/android-publishing")
        val repository: File = projectDir.resolve("build/m2")
        build(projectDir, "publishToMavenLocal", "-Dmaven.repo.local=${repository.absolutePath}")
        val group: File = repository.resolve("com/kotlin")
        val publishedFiles: List<String> =
            group.walkTopDown().filter(File::isFile).toList().map { file: File ->
                file.relativeTo(group).invariantSeparatorsPath
            }
        publishedFiles.shouldContainExactlyInAnyOrder(
            "sandbox-project/maven-metadata-local.xml",
            "sandbox-project/$VERSION/sandbox-project-$VERSION.jar",
            "sandbox-project/$VERSION/sandbox-project-$VERSION.module",
            "sandbox-project/$VERSION/sandbox-project-$VERSION.pom",
            "sandbox-project/$VERSION/sandbox-project-$VERSION-javadoc.jar",
            "sandbox-project/$VERSION/sandbox-project-$VERSION-sources.jar",
            "sandbox-project/$VERSION/sandbox-project-$VERSION-kotlin-tooling-metadata.json",
            "sandbox-project-android/maven-metadata-local.xml",
            "sandbox-project-android/$VERSION/sandbox-project-android-$VERSION.aar",
            "sandbox-project-android/$VERSION/sandbox-project-android-$VERSION.module",
            "sandbox-project-android/$VERSION/sandbox-project-android-$VERSION.pom",
            "sandbox-project-android/$VERSION/sandbox-project-android-$VERSION-javadoc.jar",
            "sandbox-project-android/$VERSION/sandbox-project-android-$VERSION-sources.jar",
            "sandbox-project-jvm/maven-metadata-local.xml",
            "sandbox-project-jvm/$VERSION/sandbox-project-jvm-$VERSION.jar",
            "sandbox-project-jvm/$VERSION/sandbox-project-jvm-$VERSION.module",
            "sandbox-project-jvm/$VERSION/sandbox-project-jvm-$VERSION.pom",
            "sandbox-project-jvm/$VERSION/sandbox-project-jvm-$VERSION-javadoc.jar",
            "sandbox-project-jvm/$VERSION/sandbox-project-jvm-$VERSION-sources.jar",
        )
        val aar: File =
            group.resolve("sandbox-project-android/$VERSION/sandbox-project-android-$VERSION.aar")
        aar.entry(ANDROID_MANIFEST).apply {
            shouldContain("""package="com.kotlin.sandbox.project"""")
            shouldContain("""android:minSdkVersion="23"""")
        }
        aar.entry(AAR_METADATA).shouldContain("minCompileSdk=35")
    }

    @Test
    fun `GIVEN android namespace, minSdk and compileSdk WHEN assembling THEN the aar uses them`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/android-namespace")
        build(projectDir, "assemble")
        val aar: File = projectDir.resolve("build/outputs/aar/android-namespace.aar")
        aar.entry(ANDROID_MANIFEST).apply {
            shouldContain("""package="com.example.custom"""")
            shouldContain("""android:minSdkVersion="26"""")
        }
        aar.entry(AAR_METADATA).shouldContain("minCompileSdk=36")
    }

    @Test
    fun `GIVEN android and jvmAndAndroid disabled WHEN building THEN there is no android target`() {
        build(xdlSandbox("$BASE_PATH/android-disabled"), "tasks", "--all").apply {
            shouldContain(lifecycle("multiplatform") { "Feature 'multiplatform' enabled on ':'" })
            shouldNotContain(ANDROID_ENABLED_LOG)
            shouldNotContain(JVM_AND_ANDROID_ENABLED_LOG)
            shouldNotContain("compileAndroidMain")
        }
    }
}

private const val BASE_PATH: String = "kotlin/multiplatform/android"

private const val VERSION: String = "9.8.3-alpha.4"

private const val ANDROID_MANIFEST: String = "AndroidManifest.xml"

private const val AAR_METADATA: String = "META-INF/com/android/build/gradle/aar-metadata.properties"

private val ANDROID_ENABLED_LOG: String =
    lifecycle("android") { "Feature 'android' enabled on ':'" }

private val JVM_AND_ANDROID_ENABLED_LOG: String =
    lifecycle("jvmAndAndroid") { "Feature 'jvmAndAndroid' enabled on ':'" }

private fun testResult(task: String, name: String): String =
    "build/test-results/$task/TEST-com.kotlin.multiplatform.$name.xml"

private fun File.entry(name: String): String =
    ZipFile(this).use { zip: ZipFile ->
        val entry: ZipEntry = requireNotNull(zip.getEntry(name)) { "$name not found in $this" }
        zip.getInputStream(entry).bufferedReader().readText()
    }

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
