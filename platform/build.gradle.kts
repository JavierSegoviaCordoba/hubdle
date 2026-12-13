import com.javiersc.hubdle.logic.kotlinVersion
import com.javiersc.hubdle.logic.mapKotlinVersion

hubdle {
    config {
        analysis()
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

    gradle { //
        testKit()
    }

    kotlin {
        jvm {
            features {
                jvmVersion(JavaVersion.VERSION_11)
                kotest.enabled(true)
            }

            main {
                dependencies {
                    implementation(gradleApi())
                    implementation(gradleKotlinDsl())
                }
            }

            testFixtures()
            functionalTest()
            integrationTest()
        }
    }
}
