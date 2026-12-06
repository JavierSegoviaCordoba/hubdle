import com.javiersc.gradle.extensions.version.catalogs.artifact
import com.javiersc.gradle.properties.extensions.getStringProperty
import com.javiersc.gradle.version.GradleVersion
import com.javiersc.hubdle.logic.mapIfKotlinVersionIsProvided
import com.javiersc.hubdle.logic.semverStage
import com.javiersc.kotlin.stdlib.isNotNullNorBlank

val kotlinVersion: String? =
    getStringProperty("kotlinVersion").orNull.takeIf(String?::isNotNullNorBlank)
val semverTagPrefix: String =
    getStringProperty("semver.tagPrefix").orNull.takeIf { it != "null" } ?: "d"

hubdle {
    config {
        analysis()
        coverage()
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
            semver { //
                tagPrefix.set("d")
                val hasSameTagPrefix: Boolean = semverTagPrefix == tagPrefix.get()
                val mappedKotlinVersion: String = kotlinVersion.orEmpty()
                val stage: String = semverStage
                if (mappedKotlinVersion.isNotBlank() && hasSameTagPrefix) {
                    mapVersion { gradleVersion: GradleVersion ->
                        gradleVersion.mapIfKotlinVersionIsProvided(mappedKotlinVersion, stage)
                    }
                }
            }
        }
        testing {
            test { //
                systemProperties["KOTLIN_VERSION"] = kotlinVersion.orEmpty()
            }
        }
    }

    gradle {
        plugin {
            gradlePlugin {
                plugins {
                    create("hubdle-declarative") {
                        id = "com.javiersc.hubdle.declarative"
                        displayName = "Hubdle Declarative"
                        description = "Conventions using Gradle Declarative"
                        implementationClass = "hubdle.declarative.HubdleDeclarativePlugin"
                        tags.set(
                            listOf(
                                "hubdle",
                                "settings",
                                "project",
                                "declarative",
                                "Gradle-Declarative",
                            )
                        )
                    }
                }
            }

            // TODO: Fix when fixed
            pluginUnderTestExternalDependencies(
                hubdle.android.tools.build.gradle,
                hubdle.jetbrains.kotlin.gradle.plugin.asProvider(),
            )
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

                    api(projects.platform)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfigAnalysis)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfigAnalysisSonar)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfigDocumentation)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfigDocumentationReadme)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfigDocumentationReadmeBadges)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfig)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeKotlin)

                    api(hubdle.android.tools.build.gradle)
                    api(hubdle.jetbrains.kotlin.gradle.plugin)
                    api(hubdle.jetbrains.kotlin.serialization)

                    api(hubdle.plugins.adarshr.test.logger.artifact)
                    api(hubdle.plugins.cash.sqldelight.artifact)
                    api(hubdle.plugins.codingfeline.buildkonfig.artifact)
                    api(hubdle.plugins.detekt.artifact)
                    api(hubdle.plugins.diffplug.gradle.spotless.artifact)
                    api(hubdle.plugins.gradle.develocity.artifact)
                    api(hubdle.plugins.gradle.plugin.publish.artifact)
                    api(hubdle.plugins.gradle.experimental.pluginEcosystem.artifact)
                    api(hubdle.plugins.gradle.test.retry.artifact)
                    api(hubdle.plugins.javiersc.kotlin.kopy.artifact)
                    api(hubdle.plugins.javiersc.semver.artifact)
                    api(hubdle.plugins.jetbrains.changelog.artifact)
                    api(hubdle.plugins.jetbrains.compose.artifact)
                    api(hubdle.plugins.jetbrains.dokka.artifact)
                    api(hubdle.plugins.jetbrains.intellij.artifact)
                    api(hubdle.plugins.jetbrains.kotlin.plugin.atomicfu.artifact)
                    api(hubdle.plugins.jetbrains.kotlin.plugin.compose.artifact)
                    api(hubdle.plugins.jetbrains.kotlin.plugin.serialization.artifact)
                    api(hubdle.plugins.jetbrains.kotlinx.binary.compatibility.validator.artifact)
                    api(hubdle.plugins.jetbrains.kotlinx.kover.artifact)
                    api(hubdle.plugins.sonarqube.artifact)
                    api(hubdle.plugins.vyarus.mkdocs.artifact)

                    compileOnly(hubdle.jetbrains.kotlin.compiler.internal.test.framework)

                    implementation(hubdle.eclipse.jgit)
                }

                resources.srcDirs(file(rootDir.resolve("gradle/hubdle")))
            }

            testFixtures()
            testFunctional {
                dependencies { //
                    implementation(testFixtures(projects.platform))
                }
            }
            testIntegration()
        }
    }
}
