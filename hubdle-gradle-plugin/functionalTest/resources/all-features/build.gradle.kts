@file:Suppress("PackageDirectoryMismatch")

hubdle {
    config {
        analysis {
            // TODO: enable Sonar once its Gradle plugin supports Isolated Projects (SCANGRADLE-437,
            //  https://github.com/SonarSource/sonar-scanner-gradle/pull/559). Sonar Gradle 7.6.0
            //  accesses the subprojects from the root project.
            sonar { //
                isEnabled.set(false)
            }
        }
        documentation {
            api()
            changelog()
            readme { //
                badges()
            }
            site { //
                analysis {}
            }
        }
        format()
        install {
            preCommits {
                applyFormat.set(true)
                assemble.set(true)
                checkAnalysis.set(true)
                checkFormat.set(true)
                checkKotlinAbi.set(true)
                tests.set(true)
                updateKotlinAbi.set(true)
            }
        }
        testing()
        versioning { //
            semver()
        }
    }

    kotlin { //
        jvm()
    }
}
