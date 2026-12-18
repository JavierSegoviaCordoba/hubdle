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

`gradle { plugin { } }` declares which Gradle features the plugins of the project are compatible
with, which the Gradle Plugin Portal shows. Publishing a plugin without them is deprecated, and
they are unknown until they are declared:

```kotlin
hubdle {
    gradle {
        plugin {
            compatibility {
                configurationCache()
                isolatedProjects()
            }
        }
    }
}
```

A plugin can override them with the
[Gradle Plugin Compatibility plugin](https://github.com/gradle/gradle-plugin-compatibility-plugin),
which `gradle { plugin { } }` applies:

```kotlin
import org.gradle.plugin.compatibility.compatibility

hubdle {
    gradle {
        plugin {
            compatibility {
                configurationCache()
                isolatedProjects()
            }
            gradlePlugin {
                plugins {
                    create("example") {
                        id = "com.example"
                        implementationClass = "com.example.ExampleGradlePlugin"
                        compatibility {
                            features {
                                isolatedProjects = false
                            }
                        }
                    }
                }
            }
        }
    }
}
```

## Gradle libraries

`gradle { library() }` is for a library that Gradle plugins use, which isn't a plugin itself, so it
doesn't apply `java-gradle-plugin` and isn't published to the Gradle Plugin Portal:

```kotlin
hubdle {
    kotlin {
        jvm()
    }

    gradle {
        library()
    }
}
```

- It adds `gradleApi()`, and `gradleTestKit()` to the test source sets, as `java-gradle-plugin`
  does for a plugin. With `extendedGradle` (`true` by default), it also adds `gradleKotlinDsl()`
  and the [Gradle Extensions](https://github.com/JavierSegoviaCordoba/gradle-extensions), as
  `gradle { plugin { } }` does.
- Its test tasks (`test`, `integrationTest`, `functionalTest`...) get the JVM arguments that
  `java-gradle-plugin` gives the tests of a plugin, which `ProjectBuilder` needs on Java 9 and
  later. Without them it fails with `module java.base does not open java.lang to unnamed module`.
- A project can't be a plugin and a library: with `gradle { plugin { } }`, `library()` does
  nothing, as the plugin already gets all of this.

```kotlin
hubdle {
    gradle {
        library {
            extendedGradle(false)
        }
    }
}
```
