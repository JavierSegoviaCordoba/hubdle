import com.javiersc.hubdle.logic.getSemverTagPrefixOrElse
import com.javiersc.hubdle.logic.kotlinVersion
import com.javiersc.hubdle.logic.mapIfKotlinVersionIsProvided
import com.javiersc.hubdle.logic.xdl
import com.javiersc.kotlin.stdlib.isNotNullNorBlank

xdl()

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
                val hasSameTagPrefix: Boolean = getSemverTagPrefixOrElse("d") == tagPrefix.get()
                if (kotlinVersion.isNotNullNorBlank() && hasSameTagPrefix) {
                    mapVersion { gradleVersion ->
                        mapIfKotlinVersionIsProvided(gradleVersion, kotlinVersion!!)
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

    gradle { //
        plugin()
    }

    kotlin {
        jvm {
            features {
                jvmVersion(JavaVersion.VERSION_17)
                kotest.enabled(true)
            }

            main {
                kotlin.srcDir(layout.buildDirectory.dir("generated/main/java"))
                dependencies {
                    api(projects.platform)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfig)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfigAnalysis)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfigBinaryCompatibilityValidator)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfigCoverage)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfigDocumentation)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfigExplicitApi)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfigFormat)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfigInstall)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfigLanguageSettings)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfigPublishing)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfigTesting)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfigVersioning)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeGradle)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeJava)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeSettings)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeKotlin)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeKotlinCompilerDevkit)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeKotlinCompilerOptions)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeKotlinGradle)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeKotlinFeatures)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeKotlinJvm)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeKotlinAndroid)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeKotlinMultiplatform)
                }
            }

            testFunctional {
                dependencies { //
                    implementation(testFixtures(projects.platform))
                    implementation(hubdle.eclipse.jgit)
                }
            }
        }
    }
}

tasks.withType<Test>().configureEach {
    systemProperty("hubdle.catalog.ktfmt.version", hubdle.versions.facebook.ktfmt.get())
    systemProperty(
        "hubdle.catalog.jetbrains.kotlin.compiler.plugin.devkit.version",
        hubdle.versions.jetbrains.kotlin.compiler.plugin.devkit.get(),
    )
}
