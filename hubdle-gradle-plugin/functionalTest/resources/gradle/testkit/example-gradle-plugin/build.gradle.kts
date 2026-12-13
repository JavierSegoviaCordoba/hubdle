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

            functionalTest {
                dependencies { //
                    runtimeOnly(projects.exampleRuntime)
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
