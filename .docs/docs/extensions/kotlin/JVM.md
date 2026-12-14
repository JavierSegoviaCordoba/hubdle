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
functional tests run. Every project that the plugin or its functional tests depend on must enable
`gradle { testKit() }`: a `kotlin { jvm() }`, `kotlin { multiplatform { } }` or Kotlin Compiler
DevKit project. For example, a multiplatform runtime that the plugin adds to the projects that
apply it:

```kotlin
// kopy-gradle-plugin/build.gradle.kts
hubdle { kotlin { jvm { functionalTest { dependencies { runtimeOnly(projects.kopyRuntime) } } } } }

// kopy-runtime/build.gradle.kts
hubdle {
    kotlin { multiplatform { jvm() } }
    gradle { testKit() }
}
```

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

- The functional tests are in `functionalTest/kotlin`, as in any other Hubdle project, and
  `functionalTest { }` configures them.
- The tests get the repository and the version from the `com.autonomousapps.plugin-under-test.repo`
  and `com.autonomousapps.plugin-under-test.version` system properties.

`gradle { plugin { } }` also applies the
[Gradle Plugin Compatibility plugin](https://github.com/gradle/gradle-plugin-compatibility-plugin),
so each plugin can declare which Gradle features it supports. The Gradle Plugin Portal shows them,
and publishing a plugin without them is deprecated:

```kotlin
import org.gradle.plugin.compatibility.compatibility

hubdle {
    gradle {
        plugin {
            gradlePlugin {
                plugins {
                    create("example") {
                        id = "com.example"
                        implementationClass = "com.example.ExampleGradlePlugin"
                        compatibility {
                            features {
                                configurationCache = true
                                isolatedProjects = true
                            }
                        }
                    }
                }
            }
        }
    }
}
```
