package com.javiersc.hubdle

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.file.shouldBeADirectory
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

/**
 * The same projects and features as the unified `all-features` sandbox, split in one build per
 * project, to compare the CI time of both approaches.
 */
internal class AllFeaturesTest : GradleTestKitTest() {

    @Test
    fun `root and library build with the configuration cache and Isolated Projects`() {
        gradleTestKitTest("$SANDBOX_PATH/root-library", name = "sandbox-project") {
            buildTwice()

            projectDir.resolve("build/reports/kover/html").shouldBeADirectory()
            val content: String = projectDir.resolve("build/reports/kover/report.xml").readText()
            content.shouldContain(libraryClass)
            content.shouldContain(rootClass)
            content.shouldNotContain("ATest")
            content.shouldNotContain("BTest")
        }
    }

    @Test
    fun `gradle plugin builds with the configuration cache and Isolated Projects`() {
        gradleTestKitTest("$SANDBOX_PATH/gradle-plugin", name = "sandbox-project") { buildTwice() }
    }

    @Test
    fun `version catalog builds with the configuration cache and Isolated Projects`() {
        gradleTestKitTest("$SANDBOX_PATH/version-catalog", name = "sandbox-project") {
            buildTwice()
        }
    }

    @Test
    fun `java builds with the configuration cache and Isolated Projects`() {
        gradleTestKitTest("$SANDBOX_PATH/java", name = "sandbox-project") { buildTwice() }
    }

    private fun org.gradle.testkit.runner.GradleRunner.buildTwice() {
        withArguments("build", "--no-scan")
        build().output.shouldContain("Isolated Projects is an incubating feature")
        build().output.shouldContain("Reusing configuration cache")
    }

    private val libraryClass: String =
        """name="com/kotlin/jvm/sandbox/project/library/BKt" sourcefilename="b.kt""""

    private val rootClass: String =
        """name="com/kotlin/jvm/sandbox/project/AKt" sourcefilename="a.kt""""
}

private const val SANDBOX_PATH: String = "all-features-split"
