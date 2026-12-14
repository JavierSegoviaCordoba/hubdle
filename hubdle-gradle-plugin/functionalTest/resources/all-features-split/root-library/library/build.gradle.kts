@file:Suppress("PackageDirectoryMismatch")

import org.jetbrains.kotlin.gradle.dsl.KotlinVersion

hubdle {
    config {
        analysis {
            // Sonar doesn't support Isolated Projects, see the root build file
            sonar { //
                isEnabled.set(false)
            }
        }
        binaryCompatibilityValidator()
        explicitApi()
        languageSettings { //
            experimentalStdlibApi()
        }
        projectConfig()
        publishing {
            mavenCentral { //
                isEnabled.set(false)
            }
        }
        testing()
    }

    gradle { //
        testKit()
    }

    kotlin {
        compilerOptions { //
            languageVersion(KotlinVersion.DEFAULT)
        }

        jvm {
            features {
                atomicfu()
                coroutines()
                extendedStdlib()
                jvmToolchain { //
                    javaVersion(JavaVersion.current())
                }
                kopy()
                kotest()
                powerAssert()
                serialization { //
                    json()
                }
                sqldelight {
                    databases { //
                        create("Database") { packageName.set("com.kotlin.jvm.sandbox.project.library") }
                    }
                }
            }

            testFixtures()
            integrationTest()
            functionalTest()
        }
    }
}
