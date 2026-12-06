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
import kotlin.test.Test

internal class HubdleKotlinMultiplatformJvmTest {

    @Test
    fun `GIVEN multiplatform jvm WHEN building THEN common and jvm sources are compiled and tested`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/jvm")
        build(projectDir, "build").shouldContain(JVM_ENABLED_LOG)
        projectDir.resolve("$CLASSES/main/$PACKAGE/KotlinMultiplatform.class").shouldBeAFile()
        projectDir.resolve("$CLASSES/main/$PACKAGE/KotlinJvm.class").shouldBeAFile()
        projectDir
            .resolve("$TEST_RESULTS/TEST-com.kotlin.multiplatform.KotlinMultiplatformTest.xml")
            .shouldBeAFile()
        projectDir
            .resolve("$TEST_RESULTS/TEST-com.kotlin.multiplatform.KotlinJvmTest.xml")
            .shouldBeAFile()
    }

    @Test
    fun `GIVEN jvm dependencies WHEN building THEN they are added to the jvm source sets`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/jvm-dependencies")
        dependencies(projectDir, "jvmMainApi").shouldContain(dependency("jvm-api"))
        dependencies(projectDir, "jvmMainImplementation")
            .shouldContain(dependency("jvm-implementation"))
        dependencies(projectDir, "jvmMainCompileOnly").shouldContain(dependency("jvm-compile-only"))
        dependencies(projectDir, "jvmMainRuntimeOnly").shouldContain(dependency("jvm-runtime-only"))
        dependencies(projectDir, "jvmTestImplementation").shouldContain(dependency("jvm-test"))
    }

    @Test
    fun `publish normal 1`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/jvm-publishing")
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
            "sandbox-project-jvm/maven-metadata-local.xml",
            "sandbox-project-jvm/$VERSION/sandbox-project-jvm-$VERSION.jar",
            "sandbox-project-jvm/$VERSION/sandbox-project-jvm-$VERSION.module",
            "sandbox-project-jvm/$VERSION/sandbox-project-jvm-$VERSION.pom",
            "sandbox-project-jvm/$VERSION/sandbox-project-jvm-$VERSION-javadoc.jar",
            "sandbox-project-jvm/$VERSION/sandbox-project-jvm-$VERSION-sources.jar",
        )
    }

    @Test
    fun `GIVEN multiplatform jvm disabled WHEN building THEN there is no jvm target`() {
        build(xdlSandbox("$BASE_PATH/jvm-disabled"), "tasks", "--all").apply {
            shouldContain(lifecycle("multiplatform") { "Feature 'multiplatform' enabled on ':'" })
            shouldNotContain(JVM_ENABLED_LOG)
            shouldNotContain("compileKotlinJvm")
        }
    }
}

private const val BASE_PATH: String = "kotlin/multiplatform/jvm"

private const val CLASSES: String = "build/classes/kotlin/jvm"

private const val PACKAGE: String = "com/kotlin/multiplatform"

private const val TEST_RESULTS: String = "build/test-results/jvmTest"

private const val VERSION: String = "9.8.3-alpha.4"

private val JVM_ENABLED_LOG: String = lifecycle("jvm") { "Feature 'jvm' enabled on ':'" }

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
