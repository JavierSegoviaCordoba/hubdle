package com.javiersc.hubdle.project.kotlin.jvm

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import java.net.URI
import kotlin.test.Test
import org.gradle.api.NamedDomainObjectCollection
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.kotlin.dsl.the
import org.gradle.kotlin.dsl.withType
import org.gradle.plugins.signing.Sign
import org.gradle.plugins.signing.SigningExtension

internal class KotlinJvmPublishingTest : GradleProjectTest() {

    @Test
    fun `publish normal 1`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            version = "9.8.3-alpha.4"

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.publishing()
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.jvm() }
            }

            project.evaluate()

            mavenPublicationCoordinates.shouldContainExactly(
                "maven=com.kotlin.jvm:sandbox-project:9.8.3-alpha.4"
            )
        }
    }

    @Test
    fun `publish snapshot 1`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            version = "3.6.7-SNAPSHOT"

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.publishing()
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.jvm() }
            }

            project.evaluate()

            mavenPublicationCoordinates.shouldContainExactly(
                "maven=com.kotlin.jvm:sandbox-project:3.6.7-SNAPSHOT"
            )
        }
    }

    @Test
    fun `publish conditional 1`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            val rootProject: Project = this
            version = "9.8.3-alpha.4"

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
            }

            project.evaluate()

            gradleProjectTest(name = "one", parent = rootProject) {
                version = "9.8.3-alpha.4"

                pluginManager.apply("com.javiersc.hubdle")
                hubdle { hubdle ->
                    hubdle.config { config ->
                        config.publishing(enabled = provider { "$version".contains("alpha") })
                        config.versioning { versioning -> versioning.isEnabled.set(false) }
                    }
                    hubdle.kotlin { kotlin -> kotlin.jvm() }
                }

                project.evaluate()

                pluginManager.hasPlugin("maven-publish").shouldBe(true)
                mavenPublicationCoordinates.shouldContainExactly(
                    "maven=com.kotlin.jvm:one:9.8.3-alpha.4"
                )
            }

            gradleProjectTest(name = "two", parent = rootProject) {
                version = "9.8.3-alpha.4"

                pluginManager.apply("com.javiersc.hubdle")
                hubdle { hubdle ->
                    hubdle.config { config ->
                        config.publishing(enabled = provider { "$version".contains("beta") })
                        config.versioning { versioning -> versioning.isEnabled.set(false) }
                    }
                    hubdle.kotlin { kotlin -> kotlin.jvm() }
                }

                project.evaluate()

                pluginManager.hasPlugin("maven-publish").shouldBe(false)
            }
        }
    }

    @Test
    fun `publish maven-local 1`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            version = "9.8.3-alpha.4"
            gradle.startParameter.setTaskNames(listOf("publishToMavenLocal"))

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.publishing()
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.jvm() }
            }

            project.evaluate()

            mavenPublicationCoordinates.shouldContainExactly(
                "maven=com.kotlin.jvm:sandbox-project:9.8.3-alpha.4"
            )
            the<SigningExtension>().isRequired.shouldBe(false)
            signTaskNames.shouldBeEmpty()
        }
    }

    @Test
    fun `publish maven-local-build-test 1`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            version = "9.8.3-alpha.4"
            gradle.startParameter.setTaskNames(listOf("publishToMavenLocalBuildTest"))

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.publishing { publishing ->
                        publishing.maven { maven ->
                            maven.repositories { repositories ->
                                repositories.maven { repository ->
                                    repository.name = "mavenLocalBuildTest"
                                    repository.url = buildRepositoryUri("mavenLocalBuildTest")
                                }
                            }
                        }
                    }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.jvm() }
            }

            project.evaluate()

            mavenPublicationCoordinates.shouldContainExactly(
                "maven=com.kotlin.jvm:sandbox-project:9.8.3-alpha.4"
            )
            repositoryNames.shouldContain("mavenLocalBuildTest")
            tasks
                .getByName("publishToMavenLocalBuildTest")
                .dependencyNames
                .shouldContain("publishAllPublicationsToMavenLocalBuildTestRepository")
            the<SigningExtension>().isRequired.shouldBe(false)
            signTaskNames.shouldBeEmpty()
        }
    }

    @Test
    fun `publish maven-local-random 1`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            version = "9.8.3-alpha.4"
            gradle.startParameter.setTaskNames(
                listOf("publishAllPublicationsToMavenLocalRandomRepository")
            )

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.publishing { publishing ->
                        publishing.maven { maven ->
                            maven.repositories { repositories ->
                                repositories.maven { repository ->
                                    repository.name = "mavenLocalRandom"
                                    repository.url = buildRepositoryUri("mavenLocalRandom")
                                }
                            }
                        }
                    }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.jvm() }
            }

            project.evaluate()

            mavenPublicationCoordinates.shouldContainExactly(
                "maven=com.kotlin.jvm:sandbox-project:9.8.3-alpha.4"
            )
            repositoryNames.shouldContain("mavenLocalRandom")
            the<SigningExtension>().isRequired.shouldBe(true)
            signTaskNames.shouldContainExactly("signMavenPublication")
            tasks
                .getByName("publishMavenPublicationToMavenLocalRandomRepository")
                .mustRunAfterNames
                .shouldContain("signMavenPublication")
        }
    }

    @Test
    fun `publish to maven central 1`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            version = "9.8.3-alpha.4"

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.publishing()
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.jvm() }
            }

            project.evaluate()

            repositoryNames.shouldContain("mavenCentral")
        }
    }

    @Test
    fun `publish without maven central 1`() {
        gradleProjectTest(sandboxPath = SANDBOX_PATH, name = "sandbox-project") {
            version = "9.8.3-alpha.4"

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.publishing { publishing ->
                        publishing.mavenCentral { mavenCentral ->
                            mavenCentral.isEnabled.set(false)
                        }
                    }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.jvm() }
            }

            project.evaluate()

            repositoryNames.shouldNotContain("mavenCentral")
            tasks.names.filter { name: String -> name.contains("MavenCentral") }.shouldBeEmpty()
        }
    }

    private val Project.mavenPublicationCoordinates: List<String>
        get() {
            val publications: NamedDomainObjectCollection<MavenPublication> =
                the<PublishingExtension>().publications.withType<MavenPublication>()
            return publications.map { publication ->
                val groupId: String = publication.groupId
                val artifactId: String = publication.artifactId
                val version: String = publication.version
                "${publication.name}=$groupId:$artifactId:$version"
            }
        }

    private val Project.repositoryNames: List<String>
        get() = the<PublishingExtension>().repositories.names.toList()

    private val Project.signTaskNames: List<String>
        get() = tasks.withType<Sign>().names.toList()

    private val Task.dependencyNames: List<String>
        get() = taskDependencies.getDependencies(this).map(Task::getName)

    private val Task.mustRunAfterNames: List<String>
        get() = mustRunAfter.getDependencies(this).map(Task::getName)

    private fun Project.buildRepositoryUri(name: String): URI =
        layout.buildDirectory.dir("$name/repository").get().asFile.toURI()
}

private const val SANDBOX_PATH: String = "kotlin/jvm/publishing"
