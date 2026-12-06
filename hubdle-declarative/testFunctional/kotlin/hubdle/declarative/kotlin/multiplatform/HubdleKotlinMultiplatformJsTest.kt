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

internal class HubdleKotlinMultiplatformJsTest {

    @Test
    fun `GIVEN multiplatform js with nodejs WHEN building THEN common and js tests run on Node`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/js")
        build(projectDir, "build").apply {
            shouldContain(JS_ENABLED_LOG)
            shouldContain(":jsNodeTest")
            shouldNotContain(":jsBrowserTest")
        }
        projectDir.resolve(testResult("KotlinMultiplatformTest")).shouldBeAFile()
        projectDir.resolve(testResult("KotlinJsTest")).shouldBeAFile()
    }

    @Test
    fun `GIVEN js dependencies WHEN building THEN they are added to the js source sets`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/js-dependencies")
        dependencies(projectDir, "jsMainApi").shouldContain(dependency("js-api"))
        dependencies(projectDir, "jsMainImplementation")
            .shouldContain(dependency("js-implementation"))
        dependencies(projectDir, "jsMainCompileOnly").shouldContain(dependency("js-compile-only"))
        dependencies(projectDir, "jsMainRuntimeOnly").shouldContain(dependency("js-runtime-only"))
        dependencies(projectDir, "jsTestImplementation").shouldContain(dependency("js-test"))
    }

    @Test
    fun `publish normal 2`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/js-publishing")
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
            "sandbox-project-js/maven-metadata-local.xml",
            "sandbox-project-js/$VERSION/sandbox-project-js-$VERSION.klib",
            "sandbox-project-js/$VERSION/sandbox-project-js-$VERSION.module",
            "sandbox-project-js/$VERSION/sandbox-project-js-$VERSION.pom",
            "sandbox-project-js/$VERSION/sandbox-project-js-$VERSION-javadoc.jar",
            "sandbox-project-js/$VERSION/sandbox-project-js-$VERSION-sources.jar",
        )
        build(projectDir, "tasks", "--all").apply {
            shouldContain("jsBrowserTest")
            shouldContain("jsNodeTest")
        }
    }

    @Test
    fun `GIVEN multiplatform js disabled WHEN building THEN there is no js target`() {
        build(xdlSandbox("$BASE_PATH/js-disabled"), "tasks", "--all").apply {
            shouldContain(lifecycle("multiplatform") { "Feature 'multiplatform' enabled on ':'" })
            shouldNotContain(JS_ENABLED_LOG)
            shouldNotContain("compileKotlinJs")
        }
    }
}

private const val BASE_PATH: String = "kotlin/multiplatform/js"

private const val VERSION: String = "9.8.3-alpha.4"

private val JS_ENABLED_LOG: String = lifecycle("js") { "Feature 'js' enabled on ':'" }

private fun testResult(name: String): String =
    "build/test-results/jsNodeTest/TEST-jsNodeTest.com.kotlin.multiplatform.$name.xml"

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
