package com.javiersc.hubdle.project.config.documentation.site

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.config.documentation.site.BuildSiteTask
import com.javiersc.hubdle.project.extensions.config.documentation.site.PreBuildSiteTask
import hubdle
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.the
import ru.vyarus.gradle.plugin.mkdocs.MkdocsExtension

internal class SiteTest : GradleProjectTest() {

    @Test
    fun `site with analysis`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.documentation { documentation -> documentation.site() }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
            }

            project.evaluate()

            val mkdocs: MkdocsExtension = the<MkdocsExtension>()
            mkdocs.sourcesDir.shouldBe("$rootDir/build/.docs")
            mkdocs.buildDir.shouldBe("$rootDir/build/docs")
            mkdocs.publish.docPath.shouldBe("_site")

            tasks.findByName(BuildSiteTask.name).shouldNotBeNull()

            val preBuildSiteTask: PreBuildSiteTask = preBuildSiteTask
            preBuildSiteTask.qodana.get().shouldBe(true)
            preBuildSiteTask.qodanaProjectKey.get().shouldBe("AxaDsdd")
            preBuildSiteTask.sonar.get().shouldBe(true)
            preBuildSiteTask.sonarProjectId.get().shouldBe("sandbox-project")

            preBuildSiteTask.run()

            mkdocsLines.shouldContainAll(
                "  - Analysis:",
                """    - Qodana: https://qodana.cloud/projects/AxaDsdd" target="_blank""",
                """    - Sonar: https://sonarcloud.io/project/overview?id=sandbox-project" target="_blank""",
            )
        }
    }

    @Test
    fun `site without analysis`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.documentation { documentation ->
                        documentation.site { site ->
                            site.analysis { analysis ->
                                analysis.qodana.set(false)
                                analysis.sonar.set(false)
                            }
                        }
                    }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
            }

            project.evaluate()

            val preBuildSiteTask: PreBuildSiteTask = preBuildSiteTask
            preBuildSiteTask.qodana.get().shouldBe(false)
            preBuildSiteTask.sonar.get().shouldBe(false)

            preBuildSiteTask.run()

            mkdocsLines.shouldNotContain("  - Analysis:")
        }
    }

    private val Project.preBuildSiteTask: PreBuildSiteTask
        get() = tasks.named<PreBuildSiteTask>(PreBuildSiteTask.NAME).get()

    private val Project.mkdocsLines: List<String>
        get() = layout.buildDirectory.file(".docs/mkdocs.yml").get().asFile.readLines()

    private companion object {
        const val SANDBOX_PATH: String = "config/documentation/site/sandbox"
    }
}
