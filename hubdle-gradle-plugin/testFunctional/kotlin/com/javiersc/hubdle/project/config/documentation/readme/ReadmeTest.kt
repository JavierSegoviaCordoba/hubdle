package com.javiersc.hubdle.project.config.documentation.readme

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.shouldBe
import java.io.File
import kotlin.test.Test

internal class ReadmeTest : GradleTestKitTest() {

    @Test
    fun `readme badges`() {
        gradleTestKitTest(sandboxPath = "config/documentation/readme/snapshot-1") {
            withArgumentsFromTXT()
            build()
            val expect: File = projectDir.resolve("README.expect.md")
            val actual: File = projectDir.resolve("README.md")

            val actualKotlinVersion: String =
                actual.readLines().first().substringAfter("kotlin-").substringBefore("-blueviolet")

            expect.readText().replace("{VERSION}", actualKotlinVersion).shouldBe(actual.readText())
        }
    }
}
