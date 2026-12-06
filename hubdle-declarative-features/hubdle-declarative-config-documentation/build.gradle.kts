import com.javiersc.gradle.extensions.version.catalogs.artifact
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
        testKit()
    }

    kotlin {
        jvm {
            features { //
                jvmVersion(JavaVersion.VERSION_17)
            }

            main {
                kotlin.srcDir(layout.buildDirectory.dir("generated/main/java"))
                dependencies {
                    api(projects.platform)
                    api(projects.hubdleDeclarativeFeatures.hubdleDeclarativeConfig)

                    api(hubdle.jetbrains.kotlin.gradle.plugin.asProvider())
                    api(hubdle.plugins.javiersc.semver.artifact)
                    api(hubdle.plugins.jetbrains.changelog.artifact)
                    api(hubdle.plugins.jetbrains.dokka.artifact)
                    api(hubdle.plugins.vyarus.mkdocs.artifact)

                    implementation(hubdle.eclipse.jgit)
                }
            }
        }
    }
}
