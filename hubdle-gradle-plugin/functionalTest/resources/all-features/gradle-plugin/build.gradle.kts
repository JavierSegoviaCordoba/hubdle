@file:Suppress("PackageDirectoryMismatch")

hubdle {
    config {
        publishing {
            gradlePortal { //
                isEnabled.set(false)
            }
            mavenCentral { //
                isEnabled.set(false)
            }
        }
    }

    gradle {
        plugin {
            gradlePlugin {
                plugins {
                    create("example") {
                        id = "com.kotlin.jvm.example"
                        implementationClass = "com.kotlin.jvm.sandbox.project.plugin.ExamplePlugin"
                    }
                }
            }
        }
    }

    kotlin {
        jvm {
            main {
                dependencies { //
                    implementation(projects.library)
                }
            }
        }
    }
}
