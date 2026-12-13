package com.javiersc.hubdle.project.config.documentation.readme

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.config.documentation.readme.badges.WriteReadmeBadgesTask
import hubdle
import io.kotest.matchers.shouldBe
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.kotlin.dsl.named

internal class ReadmeTest : GradleProjectTest() {

    @Test
    fun `readme badges without maven central and quality`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.documentation { documentation ->
                        documentation.readme { readme ->
                            readme.badges { badges ->
                                badges.mavenCentral.set(false)
                                badges.quality.set(false)
                            }
                        }
                    }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
            }

            project.evaluate()

            val writeReadmeBadgesTask: WriteReadmeBadgesTask = writeReadmeBadgesTask
            writeReadmeBadgesTask.projectGroup.get().shouldBe("com.javiersc.example")
            writeReadmeBadgesTask.projectName.get().shouldBe("example-core")
            writeReadmeBadgesTask.repoUrl
                .get()
                .shouldBe("https://github.com/JavierSegoviaCordoba/example")
            writeReadmeBadgesTask.projectKey.get().shouldBe("com.javiersc.example:sandbox-project")

            writeReadmeBadgesTask.build()

            val kotlinVersion: String = writeReadmeBadgesTask.kotlinVersion.get()
            readmeText.shouldBe(
                """
                ![Kotlin version](https://img.shields.io/badge/kotlin-$kotlinVersion-blueviolet?logo=kotlin&logoColor=white)
                [![Snapshot](https://img.shields.io/nexus/s/com.javiersc.example/example-core?server=https%3A%2F%2Foss.sonatype.org%2F&label=Snapshot)](https://oss.sonatype.org/content/repositories/snapshots/com/javiersc/example/example-core/)

                [![Build](https://img.shields.io/github/actions/workflow/status/JavierSegoviaCordoba/example/build-kotlin.yaml?label=Build&logo=GitHub)](https://github.com/JavierSegoviaCordoba/example/tree/main)
                [![Coverage](https://img.shields.io/sonar/coverage/com.javiersc.example:sandbox-project?label=Coverage&logo=SonarCloud&logoColor=white&server=https%3A%2F%2Fsonarcloud.io)](https://sonarcloud.io/dashboard?id=com.javiersc.example:sandbox-project)
                [![Tech debt](https://img.shields.io/sonar/tech_debt/com.javiersc.example:sandbox-project?label=Tech%20debt&logo=SonarCloud&logoColor=white&server=https%3A%2F%2Fsonarcloud.io)](https://sonarcloud.io/dashboard?id=com.javiersc.example:sandbox-project)

                # Title

                Description

                """
                    .trimIndent()
            )
        }
    }

    @Test
    fun `readme badges all disabled`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.documentation { documentation ->
                        documentation.readme { readme ->
                            readme.badges { badges ->
                                badges.kotlin.set(false)
                                badges.mavenCentral.set(false)
                                badges.snapshots.set(false)
                                badges.build.set(false)
                                badges.coverage.set(false)
                                badges.quality.set(false)
                                badges.techDebt.set(false)
                            }
                        }
                    }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
            }

            project.evaluate()

            writeReadmeBadgesTask.build()

            readmeText.shouldBe(
                """
                # Title

                Description

                """
                    .trimIndent()
            )
        }
    }

    @Test
    fun `readme badges only build`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.documentation { documentation ->
                        documentation.readme { readme ->
                            readme.badges { badges ->
                                badges.kotlin.set(false)
                                badges.mavenCentral.set(false)
                                badges.snapshots.set(false)
                                badges.build.set(true)
                                badges.coverage.set(false)
                                badges.quality.set(false)
                                badges.techDebt.set(false)
                            }
                        }
                    }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
            }

            project.evaluate()

            writeReadmeBadgesTask.build()

            readmeText.shouldBe(
                """
                [![Build](https://img.shields.io/github/actions/workflow/status/JavierSegoviaCordoba/example/build-kotlin.yaml?label=Build&logo=GitHub)](https://github.com/JavierSegoviaCordoba/example/tree/main)

                # Title

                Description

                """
                    .trimIndent()
            )
        }
    }

    private val Project.writeReadmeBadgesTask: WriteReadmeBadgesTask
        get() = tasks.named<WriteReadmeBadgesTask>(WriteReadmeBadgesTask.NAME).get()

    private val Project.readmeText: String
        get() = layout.projectDirectory.file("README.md").asFile.readText()

    private companion object {
        const val SANDBOX_PATH: String = "config/documentation/readme/sandbox"
    }
}
