hubdle {
    kotlin { //
        jvm()
    }

    gradle {
        plugin {
            gradlePlugin {
                plugins {
                    create("example") {
                        id = "com.kotlin.devkit.example"
                        implementationClass = "com.kotlin.devkit.ExampleGradlePlugin"
                    }
                }
            }

            compilerPluginDevKit { //
                compilerPlugin(projects.exampleCompiler)
            }
        }
    }
}
