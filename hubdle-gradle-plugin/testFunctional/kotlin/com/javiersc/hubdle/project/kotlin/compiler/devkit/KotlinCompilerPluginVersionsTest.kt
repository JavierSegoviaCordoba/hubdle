package com.javiersc.hubdle.project.kotlin.compiler.devkit

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import java.util.zip.ZipFile
import org.junit.jupiter.api.Test

internal class KotlinCompilerPluginVersionsTest : GradleTestKitTest() {

    private val basePath = "kotlin/compiler/devkit"

    @Test
    fun `DevKit compiler plugin with the Kotlin range 2_4_0 to 2_5_0`() {
        testVersions("$basePath/compiler-plugin-range")
    }

    @Test
    fun `DevKit compiler plugin with the Kotlin version options`() {
        gradleTestKitTest("$basePath/compiler-plugin-options") {
            val targets: List<String> = projectDir.resolve("TARGETS_EXPECT.txt").readLines()
            gradlew("help", "--no-scan").output.targets().shouldBe(targets)

            // `defaultTestVersion("2.4.21")`
            gradlew("defaultTest", "--dry-run", "--no-scan").output.apply {
                shouldContain(":k2421Test SKIPPED")
                shouldNotContain(":k250Test SKIPPED")
            }

            gradlew("generateTests", "--no-scan")
                .output
                .shouldContain("Task :generateTests SKIPPED")
        }
    }

    /**
     * Checks that the targets are `TARGETS_EXPECT.txt`, that the tests pass for each one with the
     * dumps of the fixture, and that the published multi-release jar has the versions of
     * `VERSIONS_EXPECT.txt`. The versions are in the fixture `gradle.properties`, so the DevKit
     * does not add the Kotlin Gradle Plugin version of the build.
     */
    private fun testVersions(path: String) {
        gradleTestKitTest(path) {
            val targets: List<String> = projectDir.resolve("TARGETS_EXPECT.txt").readLines()
            val versions: List<String> = projectDir.resolve("VERSIONS_EXPECT.txt").readLines()

            gradlew("help", "--no-scan").output.targets().shouldBe(targets)

            // The fixture has the dumps, which are the same for every version, so no dump changes
            val boxDir: File = projectDir.resolve("common/test/data/box")
            val dumps: List<String> = listOf("simple.fir.txt", "simple.ir.txt", "simple.kt")
            boxDir.list().orEmpty().sorted().shouldBe(dumps)
            val testOutput: String = gradlew("allTests", "--no-scan").output
            testOutput.shouldContain("BUILD SUCCESSFUL")
            boxDir.list().orEmpty().sorted().shouldBe(dumps)
            for (target in targets) testOutput.shouldContain("Task :${target}Test")

            val repository: File = projectDir.resolve("build/m2")
            gradlew("publishToMavenLocal", "-Dmaven.repo.local=$repository", "--no-scan")
                .output
                .shouldContain("BUILD SUCCESSFUL")
            repository.publishedVersions().shouldBe(versions)
            repository
                .publishedClasses("KotlinVersionGroup")
                .shouldBe(
                    listOf(
                        "2.4.0/com/kotlin/devkit/KotlinVersionGroup_pre2420DevKt.class",
                        "2.4.10/com/kotlin/devkit/KotlinVersionGroup_pre2420DevKt.class",
                        "2.4.20/com/kotlin/devkit/KotlinVersionGroup_post2420DevKt.class",
                        "2.4.21/com/kotlin/devkit/KotlinVersionGroup_post2420DevKt.class",
                        "2.5.0/com/kotlin/devkit/KotlinVersionGroup_post2420DevKt.class",
                    )
                )
        }
    }
}

private fun String.targets(): List<String> =
    lines()
        .map(String::trim)
        .filter { it.startsWith("TARGET ") }
        .map { it.removePrefix("TARGET ") }
        .filter { Regex("""^k\d\w*$""").matches(it) }
        .sorted()

/** The Kotlin versions inside the published multi-release jar. */
private fun File.publishedVersions(): List<String> =
    publishedEntries()
        .map { it.substringBefore('/') }
        .filter(String::isNotBlank)
        .distinct()
        .sorted()

/** The classes of the published multi-release jar whose name starts with [prefix]. */
private fun File.publishedClasses(prefix: String): List<String> =
    publishedEntries().filter { it.substringAfterLast('/').startsWith(prefix) }.sorted()

private fun File.publishedEntries(): List<String> {
    val jar: File =
        resolve("com/kotlin/devkit").walkTopDown().single {
            it.name.startsWith("sandbox-project-k") && it.name.endsWith("1.2.3.jar")
        }
    val prefix = "META-INF/kotlin/plugin/com.kotlin.devkit/versions/"
    return ZipFile(jar).use { zip ->
        zip.entries()
            .toList()
            .map { it.name }
            .filter { it.startsWith(prefix) }
            .map {
                it.removePrefix(prefix)
            }
    }
}
