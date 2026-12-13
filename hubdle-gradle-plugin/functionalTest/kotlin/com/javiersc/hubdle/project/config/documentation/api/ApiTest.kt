package com.javiersc.hubdle.project.config.documentation.api

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.file.shouldBeAFile
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import kotlin.test.Test

internal class ApiTest : GradleTestKitTest() {

    private val basePath: String = "config/documentation/api"

    @Test
    fun `aggregation 1`() {
        gradleTestKitTest("$basePath/aggregation-1") {
            gradlew("dokkaGenerate", "--no-scan")
            gradlew("dokkaGenerate", "--no-scan")
                .output
                .shouldContain("Reusing configuration cache")

            val html: File = projectDir.resolve("build/dokka/html")
            html.resolve("library/index.html").shouldBeAFile()
            html.resolve("libraries/sub/index.html").shouldBeAFile()
            val navigation: String = html.resolve("navigation.html").readText()
            navigation.shouldContain("library/index.html")
            navigation.shouldContain("sub/index.html")
            navigation.shouldNotContain("catalog")
            navigation.shouldNotContain("sample")
        }
    }
}
