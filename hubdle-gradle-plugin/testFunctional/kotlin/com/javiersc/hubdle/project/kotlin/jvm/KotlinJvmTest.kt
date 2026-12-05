package com.javiersc.hubdle.project.kotlin.jvm

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

internal class KotlinJvmTest : GradleTestKitTest() {

    private val basePath: String = "kotlin/jvm"

    private val mavenLocalPath: File =
        File(System.getProperty("user.home")).resolve(".m2/repository/com/kotlin/jvm/")

    private val projectName: String = "sandbox-project"

    @BeforeTest
    fun `clean m2_com_kotlin_jvm before test`() {
        mavenLocalPath.deleteRecursively()
    }

    @AfterTest
    fun `clean m2_com_kotlin_jvm after test`() {
        mavenLocalPath.deleteRecursively()
    }

    @Test
    fun `publish normal 1`() {
        gradleTestKitTest("$basePath/publishing/normal-1", name = projectName) {
            gradlewArgumentFromTXT()

            val publishedFiles: List<String> =
                mavenLocalPath.walkTopDown().filter(File::isFile).toList().map { file ->
                    file.relativeTo(mavenLocalPath).invariantSeparatorsPath
                }

            publishedFiles.shouldContainExactlyInAnyOrder(
                "sandbox-project/maven-metadata-local.xml",
                "sandbox-project/9.8.3-alpha.4/sandbox-project-9.8.3-alpha.4.jar",
                "sandbox-project/9.8.3-alpha.4/sandbox-project-9.8.3-alpha.4.module",
                "sandbox-project/9.8.3-alpha.4/sandbox-project-9.8.3-alpha.4.pom",
                "sandbox-project/9.8.3-alpha.4/sandbox-project-9.8.3-alpha.4-javadoc.jar",
                "sandbox-project/9.8.3-alpha.4/sandbox-project-9.8.3-alpha.4-sources.jar",
            )
        }
    }
}
