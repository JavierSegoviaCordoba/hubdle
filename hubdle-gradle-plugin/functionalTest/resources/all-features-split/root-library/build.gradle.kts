@file:Suppress("PackageDirectoryMismatch")

hubdle {
    config {
        analysis {
            // Sonar Gradle 7.6.0 doesn't support Isolated Projects, it accesses the subprojects
            // from the root project: https://github.com/SonarSource/sonar-scanner-gradle/pull/559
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
