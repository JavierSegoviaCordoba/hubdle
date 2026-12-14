package com.javiersc.hubdle

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.file.shouldBeADirectory
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

/**
 * Builds a sandbox with every Hubdle feature enabled, in the root project and in its subprojects,
 * with the configuration cache and Isolated Projects, so it checks that Hubdle's own code supports
 * both. Every new feature must be enabled in the sandbox, `all-features`.
 */
internal class AllFeaturesTest : GradleTestKitTest() {

    @Test
    fun `all features build with the configuration cache and Isolated Projects`() {
        gradleTestKitTest(SANDBOX_PATH, name = "sandbox-project") {
            // `--dry-run` configures every project, which is where Isolated Projects fails, and
            // stores the configuration cache, without downloading toolchains (as Kotlin/Native) or
            // compiling, which made this test take minutes in CI
            withArguments("build", "--dry-run", "--no-scan")
            build().output.shouldContain("Isolated Projects is an incubating feature")
            build().output.shouldContain("Reusing configuration cache")

            // The aggregated coverage report is Hubdle's settings code, so it runs for real
            withArguments(
                ":test",
                ":library:test",
                "koverXmlReport",
                "koverHtmlReport",
                "--no-scan",
            )
            build()
            projectDir.resolve("build/reports/kover/html").shouldBeADirectory()
            val content: String = projectDir.resolve("build/reports/kover/report.xml").readText()
            content.shouldContain(libraryClass)
            content.shouldContain(rootClass)
            content.shouldNotContain("ATest")
            content.shouldNotContain("BTest")
        }
    }

    private val libraryClass: String =
        """name="com/kotlin/jvm/sandbox/project/library/BKt" sourcefilename="b.kt""""

    private val rootClass: String =
        """name="com/kotlin/jvm/sandbox/project/AKt" sourcefilename="a.kt""""
}

private const val SANDBOX_PATH: String = "all-features"
