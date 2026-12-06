package hubdle.declarative.kotlin.android

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import hubdle.platform.xdlSandbox
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import kotlin.test.Test

internal class HubdleKotlinAndroidLibraryTest {

    @Test
    fun `GIVEN android library WHEN building THEN the sources and resources are compiled and tested`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/library")
        build(projectDir, "testDebugUnitTest", "assembleRelease").apply {
            shouldContain(ANDROID_ENABLED_LOG)
            shouldContain(LIBRARY_ENABLED_LOG)
        }
        projectDir
            .resolve(
                "build/test-results/testDebugUnitTest/" +
                    "TEST-com.kotlin.android.KotlinAndroidLibraryTest.xml"
            )
            .shouldBeAFile()
        val aar: File = projectDir.resolve("build/outputs/aar/library-release.aar")
        aar.entries().shouldContain("res/values/values.xml")
        aar.entry("classes.jar").shouldContain("com/kotlin/android/KotlinAndroidLibrary")
        aar.entry(ANDROID_MANIFEST).apply {
            shouldContain("""package="library"""")
            shouldContain("""android:minSdkVersion="23"""")
        }
        aar.entry(AAR_METADATA).shouldContain("minCompileSdk=35")
    }

    @Test
    fun `GIVEN android library dependencies WHEN building THEN they are added to the source sets`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/library-dependencies")
        dependencies(projectDir, "api").shouldContain(dependency("library-api"))
        dependencies(projectDir, "implementation")
            .shouldContain(dependency("library-implementation"))
        dependencies(projectDir, "compileOnly").shouldContain(dependency("library-compile-only"))
        dependencies(projectDir, "runtimeOnly").shouldContain(dependency("library-runtime-only"))
        dependencies(projectDir, "testImplementation").apply {
            shouldContain(dependency("library-test"))
            shouldContain("org.jetbrains.kotlin:kotlin-test-junit (n)")
        }
    }

    @Test
    fun `GIVEN android library with publishing WHEN publishing THEN the release variant is published`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/library-publishing")
        val repository: File = projectDir.resolve("build/m2")
        build(projectDir, "publishToMavenLocal", "-Dmaven.repo.local=${repository.absolutePath}")
        val group: File = repository.resolve("com/kotlin")
        val publishedFiles: List<String> =
            group.walkTopDown().filter(File::isFile).toList().map { file: File ->
                file.relativeTo(group).invariantSeparatorsPath
            }
        publishedFiles.shouldContainExactlyInAnyOrder(
            "sandbox-project/maven-metadata-local.xml",
            "sandbox-project/$VERSION/sandbox-project-$VERSION.aar",
            "sandbox-project/$VERSION/sandbox-project-$VERSION.module",
            "sandbox-project/$VERSION/sandbox-project-$VERSION.pom",
            "sandbox-project/$VERSION/sandbox-project-$VERSION-javadoc.jar",
            "sandbox-project/$VERSION/sandbox-project-$VERSION-sources.jar",
        )
        group
            .resolve("sandbox-project/$VERSION/sandbox-project-$VERSION.aar")
            .entry(ANDROID_MANIFEST)
            .shouldContain("""package="com.kotlin.sandbox.project"""")
    }

    @Test
    fun `GIVEN android namespace, minSdk and compileSdk WHEN assembling THEN the aar uses them`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/library-namespace")
        build(projectDir, "assembleRelease")
        val aar: File = projectDir.resolve("build/outputs/aar/library-namespace-release.aar")
        aar.entry(ANDROID_MANIFEST).apply {
            shouldContain("""package="com.example.custom"""")
            shouldContain("""android:minSdkVersion="26"""")
        }
        aar.entry(AAR_METADATA).shouldContain("minCompileSdk=36")
    }

    @Test
    fun `GIVEN android library disabled WHEN building THEN the android library plugin is not applied`() {
        build(xdlSandbox("$BASE_PATH/library-disabled"), "tasks", "--all").apply {
            shouldContain(ANDROID_ENABLED_LOG)
            shouldNotContain(LIBRARY_ENABLED_LOG)
            shouldNotContain("assembleRelease")
        }
    }
}

private const val BASE_PATH: String = "kotlin/android/library"

private const val VERSION: String = "9.8.3-alpha.4"

private const val ANDROID_MANIFEST: String = "AndroidManifest.xml"

private const val AAR_METADATA: String = "META-INF/com/android/build/gradle/aar-metadata.properties"

private val ANDROID_ENABLED_LOG: String =
    lifecycle("android") { "Feature 'android' enabled on ':'" }

private val LIBRARY_ENABLED_LOG: String =
    lifecycle("library") { "Feature 'library' enabled on ':'" }

private fun File.entries(): List<String> =
    ZipFile(this).use { zip: ZipFile -> zip.entries().toList().map(ZipEntry::getName) }

private fun File.entry(name: String): String =
    ZipFile(this).use { zip: ZipFile ->
        val entry: ZipEntry = requireNotNull(zip.getEntry(name)) { "$name not found in $this" }
        zip.getInputStream(entry).readBytes().toString(Charsets.ISO_8859_1)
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
