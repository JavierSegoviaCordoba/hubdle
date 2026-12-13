@file:Suppress("PackageDirectoryMismatch")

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
                compose()
                jvmVersion(JavaVersion.VERSION_11)
                penpot {
                    // The functional test serves a fake Penpot
                    server(providers.gradleProperty("penpot.test.server").get())
                    fileId("c6001e88-639f-8114-8008-4a9ffa926d72")
                    packageName("com.knorvic.design")
                    name("Knorvic")
                    material3 {
                        color("color.danger", slot = "error")
                    }
                }
            }

            common {
                main {
                    dependencies {
                        implementation(compose.runtime)
                        implementation(compose.foundation)
                        implementation(compose.ui)
                        implementation(compose.material3)
                    }
                }
            }

            jvm()
        }
    }
}
