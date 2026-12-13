hubdle {
    config {
        versioning { //
            isEnabled.set(false)
        }
        publishing {
            gradlePortal { //
                isEnabled.set(false)
            }
            mavenCentral { //
                isEnabled.set(false)
            }
        }
    }

    kotlin {
        jvm {
            main {
                dependencies { //
                    implementation(projects.exampleLibrary)
                }
            }
        }
    }

    gradle {
        plugin {
            gradlePlugin {
                plugins {
                    create("example") {
                        id = "com.example.testkit"
                        implementationClass = "com.example.testkit.ExamplePlugin"
                    }
                }
            }
        }
    }
}
