@file:Suppress("PackageDirectoryMismatch")

import org.jetbrains.compose.resources.ResourcesExtension

plugins {
    id("com.javiersc.hubdle")
}

hubdle {
    config {
        format { enabled(false) }

        versioning {
            isEnabled.set(false)
        }
    }

    kotlin {
        multiplatform {
            features {
                compose {
                    compose {
                        extensions.configure<ResourcesExtension> {
                            packageOfResClass = "com.example.compose.resources"
                        }
                    }
                }
                jvmVersion(JavaVersion.VERSION_11)
            }

            android {
                namespace.set("com.example.compose")
                compileSdk.set(36)
            }

            common {
                main {
                    dependencies {
                        implementation(hubdle.jetbrains.compose.runtime)
                        implementation("org.jetbrains.compose.components:components-resources:1.13.0")
                    }
                }
            }

            jvm()
        }
    }
}

