import com.javiersc.gradle.extensions.version.catalogs.artifact
import com.javiersc.hubdle.logic.kotlinVersion
import com.javiersc.hubdle.logic.mapKotlinVersion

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
            semver {
                tagPrefix.set("d")
                mapKotlinVersion("d", ::mapVersion)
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
