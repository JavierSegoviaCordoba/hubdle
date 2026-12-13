@file:Suppress("PackageDirectoryMismatch")

plugins {
    id("com.javiersc.hubdle")
}

version = "1.0.0"

hubdle {
    config {
        analysis()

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

tasks.register("printSonarCoverage") {
    val sonarProperties = tasks.named<org.sonarqube.gradle.SonarTask>("sonar").flatMap { it.properties }
    doLast {
        for ((key, value) in sonarProperties.get().filterKeys { key -> "jacoco" in key }) {
            println("$key=$value")
        }
    }
}
