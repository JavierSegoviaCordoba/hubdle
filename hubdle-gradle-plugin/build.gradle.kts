import com.javiersc.gradle.extensions.version.catalogs.artifact
import com.javiersc.hubdle.logic.GenerateHubdleTask
import com.javiersc.hubdle.logic.GenerateHubdleTask.HubdleDependency
import com.javiersc.hubdle.logic.kotlinVersion
import com.javiersc.hubdle.logic.mapKotlinVersion
import kotlin.jvm.optionals.getOrNull
import org.gradle.api.provider.Provider
import org.gradle.plugin.compatibility.compatibility
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension

// TODO: remove when Hubdle builds itself with a version whose `gradle { plugin { } }` applies it
plugins { //
    id("org.gradle.plugin-compatibility")
}

hubdle {
    config {
        analysis()
        binaryCompatibilityValidator()
        documentation { //
            api()
        }
        explicitApi()
        languageSettings { //
            experimentalStdlibApi()
        }
        projectConfig()
        publishing {
            maven {
                repositories { //
                    mavenLocalTest()
                }
            }
        }
        versioning {
            semver {
                tagPrefix.set("p")
                mapKotlinVersion("p", ::mapVersion)
            }
        }
        testing {
            test { //
                systemProperties["KOTLIN_VERSION"] = kotlinVersion.get()
            }
        }
    }

    gradle {
        plugin {
            gradlePlugin {
                plugins {
                    create("hubdle") {
                        id = "com.javiersc.hubdle"
                        displayName = "Hubdle"
                        description = "Easy setup for projects or settings"
                        implementationClass = "com.javiersc.hubdle.HubdlePlugin"
                        tags.set(listOf("hubdle"))
                        compatibility {
                            features {
                                configurationCache = true
                                // Sonar and the Kotlin Compiler Plugin DevKit aren't compatible, see #1643
                                isolatedProjects = false
                            }
                        }
                    }
                    create("hubdle project") {
                        id = "com.javiersc.hubdle.project"
                        displayName = "Hubdle project"
                        description = "Easy setup for each kind of project"
                        implementationClass = "com.javiersc.hubdle.project.HubdleProjectPlugin"
                        tags.set(listOf("hubdle-project"))
                        compatibility {
                            features {
                                configurationCache = true
                                // Sonar and the Kotlin Compiler Plugin DevKit aren't compatible, see #1643
                                isolatedProjects = false
                            }
                        }
                    }
                    create("hubdle settings") {
                        id = "com.javiersc.hubdle.settings"
                        displayName = "Hubdle settings"
                        description = "Easy settings setup"
                        implementationClass = "com.javiersc.hubdle.settings.HubdleSettingsPlugin"
                        tags.set(listOf("hubdle-settings"))
                        compatibility {
                            features {
                                configurationCache = true
                                // Sonar and the Kotlin Compiler Plugin DevKit aren't compatible, see #1643
                                isolatedProjects = false
                            }
                        }
                    }
                }
            }

        }
    }

    kotlin {
        jvm {
            features {
                jvmVersion(JavaVersion.VERSION_17)
                kotest.enabled(true)
            }

            main {
                dependencies {
                    // TODO: REMOVE WHEN FIXED
                    implementation(hubdle.javiersc.gradle.extensions)
                    implementation(hubdle.javiersc.gradle.test.extensions)

                    api(hubdle.android.tools.build.gradle)
                    api(hubdle.jetbrains.kotlin.gradle.plugin)
                    api(hubdle.jetbrains.kotlin.serialization)

                    api(hubdle.plugins.adarshr.test.logger.artifact)
                    api(hubdle.plugins.autonomousapps.testkit.artifact)
                    api(hubdle.plugins.cash.sqldelight.artifact)
                    api(hubdle.plugins.codingfeline.buildkonfig.artifact)
                    api(hubdle.plugins.detekt.artifact)
                    api(hubdle.plugins.diffplug.gradle.spotless.artifact)
                    api(hubdle.plugins.gradle.develocity.artifact)
                    api(hubdle.plugins.gradle.plugin.publish.artifact)
                    api(hubdle.plugins.gradle.test.retry.artifact)
                    api(hubdle.plugins.javiersc.kotlin.kopy.artifact)
                    api(hubdle.plugins.javiersc.semver.artifact)
                    api(hubdle.plugins.jetbrains.changelog.artifact)
                    api(hubdle.plugins.jetbrains.compose.artifact)
                    api(hubdle.plugins.jetbrains.dokka.artifact)
                    api(hubdle.plugins.jetbrains.intellij.artifact)
                    api(hubdle.plugins.jetbrains.kotlin.compiler.plugin.devkit.asProvider().artifact)
                    api(hubdle.plugins.jetbrains.kotlin.compiler.plugin.devkit.compiler.library.artifact)
                    api(hubdle.plugins.jetbrains.kotlin.compiler.plugin.devkit.compiler.plugin.artifact)
                    api(hubdle.plugins.jetbrains.kotlin.compiler.plugin.devkit.gradle.plugin.artifact)
                    api(hubdle.plugins.jetbrains.kotlin.plugin.atomicfu.artifact)
                    api(hubdle.plugins.jetbrains.kotlin.plugin.compose.artifact)
                    api(hubdle.plugins.jetbrains.kotlin.plugin.power.assert.artifact)
                    api(hubdle.plugins.jetbrains.kotlin.plugin.serialization.artifact)
                    api(hubdle.plugins.jetbrains.kotlinx.kover.artifact)
                    api(hubdle.plugins.sonarqube.artifact)
                    api(hubdle.plugins.vanniktech.maven.publish.artifact)
                    api(hubdle.plugins.vyarus.mkdocs.artifact)

                    compileOnly(hubdle.jetbrains.kotlin.compiler.internal.test.framework)
                }

                resources.srcDirs(file(rootDir.resolve("gradle/hubdle")))
            }

            testFixtures()
            functionalTest()
            integrationTest {
                dependencies { //
                    implementation(hubdle.eclipse.jgit)
                }
            }
        }
    }
}


tasks {
    val hubdleCodegen: TaskProvider<GenerateHubdleTask> =
        register<GenerateHubdleTask>("generateHubdle")

    val catalog: VersionCatalog = versionCatalogs.named("hubdle")

    val catalogDependencies: Provider<List<HubdleDependency>> = provider {
        catalog.libraryAliases
            .asSequence()
            .mapNotNull { catalog.findLibrary(it).getOrNull()?.orNull }
            .map { HubdleDependency("${it.module}", it.versionConstraint.displayName) }
            .toList()
    }

    hubdleCodegen.configure {
        group = "build"

        libraries.set(catalogDependencies)
        libraryAliases.set(provider { catalog.libraryAliases })
        pluginAliases.set(provider { catalog.pluginAliases })
    }

    the<KotlinProjectExtension>().sourceSets.named("main").configure {
        kotlin.srcDirs(hubdleCodegen)
    }

    // The sandboxes of the functional tests use the `hubdle` catalog of this repository, through
    // the `hubdle.catalog.file` Gradle property, instead of downloading the published one
    named<Test>("functionalTest").configure {
        val hubdleCatalog: File = rootDir.resolve("gradle/hubdle.libs.versions.toml")
        inputs.file(hubdleCatalog).withPathSensitivity(PathSensitivity.RELATIVE)
        environment("ORG_GRADLE_PROJECT_hubdle.catalog.file", hubdleCatalog.absolutePath)
    }
}
