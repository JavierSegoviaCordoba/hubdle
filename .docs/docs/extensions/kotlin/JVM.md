# Kotlin JVM

## Overview

- jvm
    - `isEnabled: Property<Boolean>` // false
    - `enabled(value: Boolean = true)`
    - features
        - application
        - compose
        - coroutines
        - extendedStdlib
        - gradle
        - intellij
        - kotest
        - serialization
        - toolchain
    - `main(action: Action<KotlinSourceSet>)`
    - `test(action: Action<KotlinSourceSet>)`
    - `kotlin(action: Action<KotlinJvmProjectExtension>)`


## Configuration

### Basic config

```kotlin
hubdle {
    kotlin {
        jvm()
    }
}
```

### Advanced config

```kotlin
hubdle {
    kotlin {
        jvm {
            isEnabled.set(true)
            
            features {
                coroutines()
                extendedGradle()
                extendedStdlib()
                jvmToolchain {
                    javaVersion(JavaVersion.VERSION_1_8)
                }
            }
            
            main {
                dependencies {
                    implementation(libs.some.lib)
                }
            }

            test {
                dependencies {
                    implementation(libs.some.test.lib)
                }
            }
        }
    }
}
```

## Gradle plugins

`gradle { plugin { } }` applies the [Gradle TestKit plugin](https://github.com/autonomousapps/dependency-analysis-gradle-plugin/tree/main/testkit),
which publishes the plugin and its project dependencies to `build/functionalTestRepo` before the
functional tests run. Every project that the plugin depends on must enable `gradle { testKit() }`.

```kotlin
hubdle {
    kotlin {
        jvm()
    }

    gradle {
        plugin {
            gradlePlugin {
                plugins {
                    create("example") {
                        id = "com.example"
                        implementationClass = "com.example.ExampleGradlePlugin"
                    }
                }
            }
        }
    }
}
```

- The functional tests are in `testFunctional/kotlin`, as in any other Hubdle project. Don't use
  `testFunctional { }`: the TestKit plugin creates them, in the `functionalTest` source set.
- The tests get the repository and the version from the `com.autonomousapps.plugin-under-test.repo`
  and `com.autonomousapps.plugin-under-test.version` system properties.
