@file:Suppress("PackageDirectoryMismatch")

plugins {
    id("com.javiersc.hubdle")
}

version = "1.0.0"

// The Sonar Gradle plugin is not compatible with Isolated Projects
val isSonarEnabled: Boolean = providers.gradleProperty("sandbox.sonar").orNull == "true"

hubdle {
    config {
        if (isSonarEnabled) {
            analysis {
                detekt {
                    isEnabled.set(false)
                }
            }
        }

        format {
            isEnabled.set(false)
        }

        versioning {
            isEnabled.set(false)
        }
    }

    kotlin {
        jvm()
    }
}

if (isSonarEnabled) {
    tasks.register("printSonarCoverage") {
        val sonarProperties =
            tasks.named<org.sonarqube.gradle.SonarTask>("sonar").flatMap { it.properties }
        doLast {
            for ((key, value) in sonarProperties.get().filterKeys { key -> "jacoco" in key }) {
                println("$key=$value")
            }
        }
    }
}
