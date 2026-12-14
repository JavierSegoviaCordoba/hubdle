package com.javiersc.hubdle.project.gradle

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.gradle.HubdleGradlePluginExtension
import hubdle
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldContainOnly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import kotlin.test.Test
import org.gradle.api.NamedDomainObjectCollection
import org.gradle.api.Project
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.kotlin.dsl.the
import org.gradle.kotlin.dsl.withType
import org.gradle.plugin.compatibility.CompatibleFeatures
import org.gradle.plugin.compatibility.compatibility
import org.gradle.plugin.devel.GradlePluginDevelopmentExtension
import org.gradle.plugin.devel.PluginDeclaration
import org.gradle.plugin.devel.tasks.ValidatePlugins

internal class GradleTest : GradleProjectTest() {

    @Test
    fun `gradle plugin without publishing 1`() {
        gradleProjectTest(name = "sandbox") {
            version = "9.8.3-alpha.4"

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.format { format -> format.isEnabled.set(false) }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.gradle { gradle -> gradle.plugin() }
                hubdle.kotlin { kotlin -> kotlin.jvm() }
            }

            project.evaluate()

            remotePublishingNames.shouldBeEmpty()
        }
    }

    @Test
    fun `gradle plugin compatibility 1`() {
        gradlePluginCompatibilityTest(
            compatibility = { compatibility ->
                compatibility.configurationCache()
                compatibility.isolatedProjects()
            }
        ) {
            pluginManager.hasPlugin("org.gradle.plugin-compatibility").shouldBeTrue()
            features("first").configurationCache.orNull.shouldBe(true)
            features("first").isolatedProjects.orNull.shouldBe(true)
            features("second").configurationCache.orNull.shouldBe(true)
            features("second").isolatedProjects.orNull.shouldBe(false)
        }
    }

    @Test
    fun `gradle plugin compatibility unknown by default 1`() {
        gradlePluginCompatibilityTest {
            features("first").configurationCache.orNull.shouldBeNull()
            features("first").isolatedProjects.orNull.shouldBeNull()
            features("second").isolatedProjects.orNull.shouldBe(false)
        }
    }

    /**
     * `first` keeps the project compatibility, `second` declares it is not Isolated Projects ready.
     */
    private fun gradlePluginCompatibilityTest(
        compatibility: (HubdleGradlePluginExtension.Compatibility) -> Unit = {},
        test: Project.() -> Unit,
    ) {
        gradleProjectTest(name = "sandbox") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.format { format -> format.isEnabled.set(false) }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.gradle { gradle ->
                    gradle.plugin { plugin ->
                        plugin.compatibility(compatibility)
                        plugin.gradlePlugin { gradlePlugin ->
                            gradlePlugin.plugins.create("first") { declaration ->
                                declaration.id = "com.example.first"
                                declaration.implementationClass = "com.example.FirstPlugin"
                            }
                            gradlePlugin.plugins.create("second") { declaration ->
                                declaration.id = "com.example.second"
                                declaration.implementationClass = "com.example.SecondPlugin"
                                declaration.compatibility { declarationCompatibility ->
                                    declarationCompatibility.features { features ->
                                        features.isolatedProjects.set(false)
                                    }
                                }
                            }
                        }
                    }
                }
                hubdle.kotlin { kotlin -> kotlin.jvm() }
            }

            project.evaluate()

            test()
        }
    }

    private fun Project.features(plugin: String): CompatibleFeatures {
        var features: CompatibleFeatures? = null
        the<GradlePluginDevelopmentExtension>().plugins.getByName(plugin).compatibility {
            compatibility ->
            compatibility.features { compatibleFeatures -> features = compatibleFeatures }
        }
        return checkNotNull(features)
    }

    @Test
    fun `gradle plugin without remote repositories 1`() {
        gradleProjectTest(name = "sandbox") {
            version = "9.8.3-alpha.4"

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.format { format -> format.isEnabled.set(false) }
                    config.publishing { publishing ->
                        publishing.gradlePortal { gradlePortal ->
                            gradlePortal.isEnabled.set(false)
                        }
                        publishing.mavenCentral { mavenCentral ->
                            mavenCentral.isEnabled.set(false)
                        }
                    }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.gradle { gradle -> gradle.plugin() }
                hubdle.kotlin { kotlin -> kotlin.jvm() }
            }

            project.evaluate()

            remotePublishingNames.shouldBeEmpty()
        }
    }

    /** The Gradle Plugin Portal plugin and tasks, and the Maven Central repository and tasks. */
    private val Project.remotePublishingNames: List<String>
        get() {
            val plugin: List<String> =
                listOf("com.gradle.plugin-publish").filter(pluginManager::hasPlugin)
            val repositories: List<String> =
                the<PublishingExtension>().repositories.names.filter { name: String ->
                    name.equals("mavenCentral", ignoreCase = true)
                }
            val tasks: List<String> =
                tasks.names.filter { name: String ->
                    name == "publishPlugins" || name.contains("MavenCentral")
                }
            return plugin + repositories + tasks
        }

    @Test
    fun `gradle plugin 1`() {
        gradleProjectTest(name = "sandbox") {
            group = "random.gradle.test"
            version = "9.8.3-alpha.4"

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.format { format -> format.isEnabled.set(false) }
                    config.publishing()
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.gradle { gradle ->
                    gradle.plugin { plugin ->
                        plugin.gradlePlugin { gradlePlugin ->
                            gradlePlugin.plugins.create("sandbox") { sandbox ->
                                sandbox.id = "com.javiersc.sandbox"
                                sandbox.displayName = "Sandbox"
                                sandbox.description = "Sandbox plugin"
                                sandbox.implementationClass = "com.javiersc.sandbox.SandboxPlugin"
                                sandbox.tags.set(listOf("sandbox"))
                            }
                        }
                    }
                }
                hubdle.kotlin { kotlin -> kotlin.jvm() }
            }

            project.evaluate()

            pluginManager.hasPlugin("org.gradle.java-gradle-plugin").shouldBeTrue()
            pluginManager.hasPlugin("org.gradle.maven-publish").shouldBeTrue()
            remotePublishingNames.shouldContainAll(
                "com.gradle.plugin-publish",
                "mavenCentral",
                "publishPlugins",
            )

            val sandboxPlugin: PluginDeclaration =
                the<GradlePluginDevelopmentExtension>().plugins.getByName("sandbox")
            sandboxPlugin.id.shouldBe("com.javiersc.sandbox")
            sandboxPlugin.implementationClass.shouldBe("com.javiersc.sandbox.SandboxPlugin")

            val stricterValidations: List<Boolean> =
                tasks.withType<ValidatePlugins>().map { validatePlugins ->
                    validatePlugins.enableStricterValidation.get()
                }
            stricterValidations.shouldContainOnly(true)

            val publications: NamedDomainObjectCollection<MavenPublication> = mavenPublications
            val coordinates: List<String> = publications.map { publication ->
                "${publication.name}=${publication.groupId}:${publication.artifactId}"
            }
            coordinates.shouldContainExactlyInAnyOrder(
                "pluginMaven=random.gradle.test:sandbox",
                "sandboxPluginMarkerMaven=com.javiersc.sandbox:com.javiersc.sandbox.gradle.plugin",
            )

            val versions: List<String> = publications.map(MavenPublication::getVersion)
            versions.shouldContainOnly("9.8.3-alpha.4")
        }
    }

    @Test
    fun `gradle version catalog 1`() {
        gradleProjectTest(name = "sandbox") {
            group = "random.gradle.test"
            version = "9.8.3-alpha.4"

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.format { format -> format.isEnabled.set(false) }
                    config.publishing()
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.gradle { gradle -> gradle.versionCatalogs() }
            }

            project.evaluate()

            pluginManager.hasPlugin("org.gradle.version-catalog").shouldBeTrue()

            val publications: NamedDomainObjectCollection<MavenPublication> = mavenPublications
            val coordinates: List<String> = publications.map { publication ->
                "${publication.name}=${publication.groupId}:${publication.artifactId}"
            }
            coordinates.shouldContainExactlyInAnyOrder("maven=random.gradle.test:sandbox")

            val versions: List<String> = publications.map(MavenPublication::getVersion)
            versions.shouldContainOnly("9.8.3-alpha.4")
        }
    }

    private val Project.mavenPublications: NamedDomainObjectCollection<MavenPublication>
        get() = the<PublishingExtension>().publications.withType<MavenPublication>()
}
