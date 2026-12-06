package hubdle.declarative.kotlin.compiler.devkit

import com.autonomousapps.kit.GradleBuilder
import hubdle.platform.LogFixture.lifecycle
import hubdle.platform.xdlGradleVersion
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import kotlin.test.Test

internal class HubdleKotlinCompilerPluginTest {

    @Test
    fun `GIVEN compilerPlugin WHEN testing and publishing THEN the tests run AND the jar is multi-release`() {
        val projectDir: File = devKitSandbox("$BASE_PATH/compiler-plugin-publishing")
        val repository: File = projectDir.resolve("build/m2")
        build(projectDir, "allTests", "publishToMavenLocal", "-Dmaven.repo.local=$repository")
            .shouldContain(ENABLED_LOG)

        projectDir
            .resolve("common/test/data/box")
            .fileNames()
            .shouldContainExactlyInAnyOrder("simple.fir.txt", "simple.ir.txt", "simple.kt")
        projectDir
            .resolve("build/test-gen")
            .walkTopDown()
            .filter { file: File -> file.name == "JvmBoxTestGenerated.java" }
            .map(File::readText)
            .filter { text: String -> text.contains("public void testSimple()") }
            .toList()
            .shouldNotBeEmpty()

        val groupDir: File = repository.resolve("com/kotlin/devkit")
        val rootDir: File = groupDir.resolve("$NAME_PUBLISHING/1.2.3")
        rootDir.resolve("$NAME_PUBLISHING-1.2.3.module").shouldBeAFile()
        rootDir.resolve("$NAME_PUBLISHING-1.2.3.pom").shouldBeAFile()

        val targetDirs: List<File> =
            groupDir.listFiles().orEmpty().filter { file: File ->
                file.name.startsWith("$NAME_PUBLISHING-k")
            }
        targetDirs.shouldHaveSize(1)
        val target: String = targetDirs.single().name
        val targetDir: File = targetDirs.single().resolve("1.2.3")
        targetDir.resolve("$target-1.2.3.module").shouldBeAFile()
        targetDir.resolve("$target-1.2.3-sources.jar").shouldBeAFile()
        val pom: String = targetDir.resolve("$target-1.2.3.pom").readText()
        pom.shouldContain("<name>Sandbox name</name>")
        pom.shouldNotContain("<dependencies>")

        ZipFile(targetDir.resolve("$target-1.2.3.jar")).use { jar: ZipFile ->
            val entries: List<String> = jar.entries().toList().map(ZipEntry::getName)
            val manifest: String =
                jar.getInputStream(jar.getEntry("META-INF/MANIFEST.MF")).reader().readText()
            manifest.shouldContain("Kotlin-Compiler-Plugin-Multi-Release: true")
            entries.shouldContain(
                "META-INF/services/org.jetbrains.kotlin.compiler.plugin.CompilerPluginRegistrar"
            )
            entries.shouldContain(
                "META-INF/services/org.jetbrains.kotlin.compiler.plugin.CommandLineProcessor"
            )
            entries
                .filter { entry: String ->
                    entry.startsWith("META-INF/kotlin/plugin/com.kotlin.devkit/versions/")
                }
                .filter { entry: String ->
                    entry.endsWith("/com/kotlin/devkit/DevKitPluginRegistrar.class")
                }
                .shouldNotBeEmpty()
            entries
                .filter { entry: String -> entry.startsWith("com/kotlin/devkit/DevKitPlugin") }
                .shouldBeEmpty()
        }
    }

    @Test
    fun `GIVEN dumps WHEN deleting the compiler text test files THEN only the dumps are deleted`() {
        val projectDir: File = devKitSandbox("$BASE_PATH/compiler-plugin")
        val commonDumpsDir: File = projectDir.resolve("common/test/data/dumps")
        val jsDumpsDir: File = projectDir.resolve("js/test/data/dumps")
        val dumps: List<File> =
            listOf(
                commonDumpsDir.resolve("TODO.fir.txt"),
                commonDumpsDir.resolve("disabled.fir.ir.txt"),
                commonDumpsDir.resolve("foo.2420.fir.patch"),
                commonDumpsDir.resolve("foo.2420.fir.txt"),
                commonDumpsDir.resolve("foo.fir.txt"),
                commonDumpsDir.resolve("foo.kt"),
                jsDumpsDir.resolve("bar.fir.txt"),
                jsDumpsDir.resolve("bar.kt"),
            )
        for (dump: File in dumps) {
            dump.parentFile.mkdirs()
            dump.writeText("DUMP")
        }

        build(projectDir, DeleteCompilerTextTestFiles.NAME)

        commonDumpsDir
            .fileNames()
            .shouldContainExactlyInAnyOrder("TODO.fir.txt", "disabled.fir.ir.txt", "foo.kt")
        jsDumpsDir.fileNames().shouldContainExactlyInAnyOrder("bar.kt")
    }

    @Test
    fun `GIVEN pluginId, classLoaderId and generatedClassesPackage WHEN configuring THEN the DevKit uses them`() {
        build(devKitSandbox("$BASE_PATH/compiler-plugin-ids"), "help")
            .shouldContain(
                devKitLog(
                    pluginId = "com.kotlin.devkit.plugin",
                    classLoaderId = "com.kotlin.devkit.loader",
                    generatedClassesPackage = "com.kotlin.devkit.generated",
                    generateTests = true,
                )
            )
    }

    @Test
    fun `GIVEN the Kotlin versions 2_4_0 to 2_5_0 WHEN configuring THEN each version is a target AND the hierarchy is split`() {
        val output: String =
            build(devKitSandbox("$BASE_PATH/compiler-plugin-version-range"), "tasks", "--all")
        for (target: String in listOf("k240", "k2410", "k2420", "k2421", "k250")) {
            output.shouldContain("${target}Test ")
        }
        output.shouldContain(sourceSetLog("pre2420DevMain", "pre2420Dev/main"))
        output.shouldContain(sourceSetLog("post2420DevMain", "post2420Dev/main"))
    }

    @Test
    fun `GIVEN the Kotlin version options WHEN configuring THEN the DevKit uses them`() {
        val projectDir: File = devKitSandbox("$BASE_PATH/compiler-plugin-version-options")
        val output: String = build(projectDir, "tasks", "--all")
        for (target: String in VERSION_OPTIONS_TARGETS) output.shouldContain("${target}Test ")
        output.shouldNotContain("k250Test ")
        output.shouldContain(
            devKitLog(
                pluginId = "com.kotlin.devkit",
                classLoaderId = "com.kotlin.devkit",
                generatedClassesPackage = "com.kotlin.devkit",
                generateTests = false,
            )
        )
        build(projectDir, "defaultTest", "--dry-run").shouldContain(":k2421Test SKIPPED")
    }

    @Test
    fun `GIVEN compilerPlugin disabled WHEN configuring THEN the DevKit is not applied`() {
        build(devKitSandbox("$BASE_PATH/compiler-plugin-disabled"), "tasks", "--all").apply {
            shouldNotContain(ENABLED_LOG)
            shouldNotContain(DeleteCompilerTextTestFiles.NAME)
        }
    }
}

private const val BASE_PATH: String = "kotlin/compiler/devkit"

private const val NAME: String = "compilerPlugin"

private const val NAME_PUBLISHING: String = "compiler-plugin-publishing"

private const val LOGGING_ENABLED: String = "-Phubdle.logging.enabled=true"

private val ENABLED_LOG: String = lifecycle(NAME) { "Feature '$NAME' enabled on ':'" }

private val VERSION_OPTIONS_TARGETS: List<String> =
    listOf(
        "k2410",
        "k2420",
        "k2420_beta1",
        "k2420_beta2",
        "k2420_rc",
        "k2420_rc2",
        "k2420_rc3",
        "k2421",
    )

private fun devKitLog(
    pluginId: String,
    classLoaderId: String,
    generatedClassesPackage: String,
    generateTests: Boolean,
): String =
    lifecycle(NAME) {
        "Project ':' uses the DevKit with pluginId=$pluginId, classLoaderId=$classLoaderId, " +
            "generatedClassesPackage=$generatedClassesPackage, generateTests=$generateTests"
    }

private fun sourceSetLog(sourceSet: String, directory: String): String =
    lifecycle(NAME) { "Project ':' maps the source set '$sourceSet' to '$directory'" }

private fun File.fileNames(): List<String> =
    walkTopDown().filter(File::isFile).map(File::getName).toList()

private fun build(projectDir: File, vararg arguments: String): String =
    GradleBuilder.build(xdlGradleVersion, projectDir, *arguments, LOGGING_ENABLED).output
