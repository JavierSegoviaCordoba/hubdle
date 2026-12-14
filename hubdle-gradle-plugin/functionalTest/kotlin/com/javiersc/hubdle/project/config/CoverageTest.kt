package com.javiersc.hubdle.project.config

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.file.shouldBeADirectory
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlin.test.Test

internal class CoverageTest : GradleTestKitTest() {

    @Test
    fun `coverage 1`() {
        gradleTestKitTest("config/coverage/1", name = "sandbox-project") {
            withArguments("build", "--no-scan")
            build().output.shouldContain("Isolated Projects is an incubating feature")
            build().output.shouldContain("Reusing configuration cache")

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
