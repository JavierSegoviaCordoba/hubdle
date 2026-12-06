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
            pluginUnderTestProjects(projects.hubdleDeclarative)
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
                    implementation(hubdle.javiersc.gradle.extensions)
                    implementation(hubdle.javiersc.gradle.test.extensions)

                    api(projects.platform)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfigAnalysis)

                    api(hubdle.plugins.sonarqube.artifact)
                }

                resources.srcDirs(file(rootDir.resolve("gradle/hubdle")))
            }

            testFixtures()
            testFunctional {
                dependencies { //
                    implementation(projects.hubdleDeclarative)
                    implementation(testFixtures(projects.platform))
                }
            }
            testIntegration()
        }
    }
}
