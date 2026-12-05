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
        publishing()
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
            test {
                systemProperties["KOTLIN_VERSION"] = kotlinVersion.orEmpty()
                jvmArgs("--add-opens=java.base/java.lang=ALL-UNNAMED")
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
                kotlin.srcDir(layout.buildDirectory.dir("generated/main/java"))
                dependencies {
                    compileOnly(gradleApi())
                    compileOnly(gradleKotlinDsl())
                }
            }

            testFixtures {
                dependencies {
                    implementation(gradleApi())
                    implementation(gradleTestKit())
                    implementation(hubdle.javiersc.gradle.test.extensions)
                }
            }
            testFunctional()
            testIntegration {
                dependencies {
                    implementation(gradleApi())
                    implementation(hubdle.javiersc.gradle.test.extensions)
                }
            }
        }
    }
}
