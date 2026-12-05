package com.javiersc.hubdle.project.kotlin.multiplatform

import com.javiersc.gradle.testkit.test.extensions.GradleTestKitTest
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

internal class KotlinMultiplatformTest : GradleTestKitTest() {

    private val basePath: String = "kotlin/multiplatform"

    private val repositoryPath: File =
        File(System.getProperty("user.home")).resolve(".m2/repository")

    private val projectName: String = "sandbox-project"

    @BeforeTest
    fun `clean m2_com_kotlin_multiplatform before test`() {
        repositoryPath.resolve("com/kotlin").deleteRecursively()
    }

    @AfterTest
    fun `clean m2_com_kotlin_multiplatform after test`() {
        repositoryPath.resolve("com/kotlin").deleteRecursively()
    }

    @Test
    fun `publish normal 1`() {
        val multiplatformDir: File = repositoryPath.resolve("com/kotlin/normal-one")

        gradleTestKitTest("$basePath/publishing/normal-1", name = projectName) {
            gradlewArgumentFromTXT()

            val publishedFiles: List<String> =
                multiplatformDir.walkTopDown().filter(File::isFile).toList().map { file ->
                    file.relativeTo(multiplatformDir).invariantSeparatorsPath
                }

            publishedFiles.shouldContainExactlyInAnyOrder(
                "sandbox-project/maven-metadata-local.xml",
                "sandbox-project/9.8.3-alpha.4/sandbox-project-9.8.3-alpha.4.jar",
                "sandbox-project/9.8.3-alpha.4/sandbox-project-9.8.3-alpha.4.module",
                "sandbox-project/9.8.3-alpha.4/sandbox-project-9.8.3-alpha.4.pom",
                "sandbox-project/9.8.3-alpha.4/sandbox-project-9.8.3-alpha.4-javadoc.jar",
                "sandbox-project/9.8.3-alpha.4/sandbox-project-9.8.3-alpha.4-sources.jar",
                "sandbox-project/9.8.3-alpha.4/" +
                    "sandbox-project-9.8.3-alpha.4-kotlin-tooling-metadata.json",
                "sandbox-project-jvm/maven-metadata-local.xml",
                "sandbox-project-jvm/9.8.3-alpha.4/sandbox-project-jvm-9.8.3-alpha.4.jar",
                "sandbox-project-jvm/9.8.3-alpha.4/sandbox-project-jvm-9.8.3-alpha.4.module",
                "sandbox-project-jvm/9.8.3-alpha.4/sandbox-project-jvm-9.8.3-alpha.4.pom",
                "sandbox-project-jvm/9.8.3-alpha.4/sandbox-project-jvm-9.8.3-alpha.4-javadoc.jar",
                "sandbox-project-jvm/9.8.3-alpha.4/sandbox-project-jvm-9.8.3-alpha.4-sources.jar",
                "sandbox-project-linuxx64/maven-metadata-local.xml",
                "sandbox-project-linuxx64/9.8.3-alpha.4/sandbox-project-linuxx64-9.8.3-alpha.4.klib",
                "sandbox-project-linuxx64/9.8.3-alpha.4/" +
                    "sandbox-project-linuxx64-9.8.3-alpha.4.module",
                "sandbox-project-linuxx64/9.8.3-alpha.4/sandbox-project-linuxx64-9.8.3-alpha.4.pom",
                "sandbox-project-linuxx64/9.8.3-alpha.4/" +
                    "sandbox-project-linuxx64-9.8.3-alpha.4-javadoc.jar",
                "sandbox-project-linuxx64/9.8.3-alpha.4/" +
                    "sandbox-project-linuxx64-9.8.3-alpha.4-sources.jar",
            )
        }
    }
}
