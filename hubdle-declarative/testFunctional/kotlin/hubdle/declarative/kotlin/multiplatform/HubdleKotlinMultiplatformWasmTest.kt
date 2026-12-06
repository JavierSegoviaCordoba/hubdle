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

internal class HubdleKotlinMultiplatformWasmTest {

    @Test
    fun `GIVEN wasm js with nodejs and wasi with wasmtime WHEN building THEN their tests run`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/wasm")
        build(projectDir, "build").apply {
            shouldContain(WASM_ENABLED_LOG)
            shouldContain(WASM_JS_ENABLED_LOG)
            shouldContain(WASM_WASI_ENABLED_LOG)
            shouldContain(":wasmJsNodeTest")
            shouldContain(":wasmWasiWasmtimeTest")
        }
        projectDir.resolve(testResult("wasmJsNodeTest", "KotlinMultiplatformTest")).shouldBeAFile()
        projectDir.resolve(testResult("wasmJsNodeTest", "KotlinWasmJsTest")).shouldBeAFile()
        projectDir
            .resolve(testResult("wasmWasiWasmtimeTest", "KotlinMultiplatformTest"))
            .shouldBeAFile()
        projectDir.resolve(testResult("wasmWasiWasmtimeTest", "KotlinWasmWasiTest")).shouldBeAFile()
    }

    @Test
    fun `GIVEN wasm dependencies WHEN building THEN they are added to the wasm source sets`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/wasm-dependencies")
        dependencies(projectDir, "wasmJsMainApi").shouldContain(dependency("wasm-js-api"))
        dependencies(projectDir, "wasmJsMainImplementation").apply {
            shouldContain(dependency("wasm-implementation"))
            shouldContain(dependency("wasm-js-implementation"))
        }
        dependencies(projectDir, "wasmJsMainCompileOnly")
            .shouldContain(dependency("wasm-js-compile-only"))
        dependencies(projectDir, "wasmJsMainRuntimeOnly")
            .shouldContain(dependency("wasm-js-runtime-only"))
        dependencies(projectDir, "wasmJsTestImplementation").apply {
            shouldContain(dependency("wasm-test"))
            shouldContain(dependency("wasm-js-test"))
        }
        dependencies(projectDir, "wasmWasiMainImplementation").apply {
            shouldContain(dependency("wasm-implementation"))
            shouldContain(dependency("wasm-wasi-implementation"))
        }
        dependencies(projectDir, "wasmWasiTestImplementation").apply {
            shouldContain(dependency("wasm-test"))
            shouldContain(dependency("wasm-wasi-test"))
        }
    }

    @Test
    fun `publish normal 2`() {
        val projectDir: File = xdlSandbox("$BASE_PATH/wasm-publishing")
        val repository: File = projectDir.resolve("build/m2")
        build(projectDir, "publishToMavenLocal", "-Dmaven.repo.local=${repository.absolutePath}")
        val group: File = repository.resolve("com/kotlin")
        val publishedFiles: List<String> =
            group.walkTopDown().filter(File::isFile).toList().map { file: File ->
                file.relativeTo(group).invariantSeparatorsPath
            }
        publishedFiles.shouldContainExactlyInAnyOrder(
            buildList {
                add("sandbox-project/maven-metadata-local.xml")
                add("sandbox-project/$VERSION/sandbox-project-$VERSION.jar")
                add("sandbox-project/$VERSION/sandbox-project-$VERSION.module")
                add("sandbox-project/$VERSION/sandbox-project-$VERSION.pom")
                add("sandbox-project/$VERSION/sandbox-project-$VERSION-javadoc.jar")
                add("sandbox-project/$VERSION/sandbox-project-$VERSION-sources.jar")
                add(
                    "sandbox-project/$VERSION/sandbox-project-$VERSION-kotlin-tooling-metadata.json"
                )
                addAll(publishedTargetFiles("sandbox-project-wasm-js"))
                addAll(publishedTargetFiles("sandbox-project-wasm-wasi"))
            }
        )
        build(projectDir, "tasks", "--all").apply {
            shouldContain("wasmJsBrowserTest")
            shouldContain("wasmJsD8Test")
            shouldContain("wasmJsNodeTest")
            shouldContain("wasmWasiWasmtimeTest")
        }
    }

    @Test
    fun `GIVEN wasm disabled WHEN building THEN there are no wasm targets`() {
        build(xdlSandbox("$BASE_PATH/wasm-disabled"), "tasks", "--all").apply {
            shouldContain(lifecycle("multiplatform") { "Feature 'multiplatform' enabled on ':'" })
            shouldNotContain(WASM_ENABLED_LOG)
            shouldNotContain(WASM_JS_ENABLED_LOG)
            shouldNotContain(WASM_WASI_ENABLED_LOG)
            shouldNotContain("compileKotlinWasmJs")
            shouldNotContain("compileKotlinWasmWasi")
        }
    }
}

private const val BASE_PATH: String = "kotlin/multiplatform/wasm"

private const val VERSION: String = "9.8.3-alpha.4"

private val WASM_ENABLED_LOG: String = lifecycle("wasm") { "Feature 'wasm' enabled on ':'" }

private val WASM_JS_ENABLED_LOG: String = lifecycle("js") { "Feature 'js' enabled on ':'" }

private val WASM_WASI_ENABLED_LOG: String = lifecycle("wasi") { "Feature 'wasi' enabled on ':'" }

private fun publishedTargetFiles(artifact: String): List<String> =
    listOf(
        "$artifact/maven-metadata-local.xml",
        "$artifact/$VERSION/$artifact-$VERSION.klib",
        "$artifact/$VERSION/$artifact-$VERSION.module",
        "$artifact/$VERSION/$artifact-$VERSION.pom",
        "$artifact/$VERSION/$artifact-$VERSION-javadoc.jar",
        "$artifact/$VERSION/$artifact-$VERSION-sources.jar",
    )

private fun testResult(task: String, name: String): String =
    "build/test-results/$task/TEST-$task.com.kotlin.multiplatform.$name.xml"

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
