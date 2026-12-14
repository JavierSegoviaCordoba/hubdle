# Android

## Overview

- android
    - `isEnabled: Property<Boolean>` // false
    - `enabled(value: Boolean = true)`
    - `namespace: Property<String>` // the project group and name, as `com.example.app`
    - `minSdk: Property<Int>` // 24
    - `compileSdk: Property<Int>` // 37
    - `compileSdkMinor: Property<Int>` // 1 with the default `compileSdk`, else no value
    - `targetSdk: Property<Int>` // 37
    - application
        - `isEnabled: Property<Boolean>` // false
        - `enabled(value: Boolean = true)`
        - features
            - compose
            - coroutines
            - extendedStdlib
            - kotest
            - serialization
            - toolchain
        - `applicationId: Property<String>` // `namespace`
        - `versionCode: Property<Int>` // 1
        - `versionName: Property<String>` // 0.1.0
        - `configuration(name: String, action: Action<Configuration>)`
        - `sourceSet(name: String, action: Action<AndroidSourceSet>)`
        - `main(action: Action<AndroidSourceSet>)`
        - `test(action: Action<AndroidSourceSet>)`
        - `AndroidSourceSet.dependencies(action: Action<HubdleSourceSetDependencies>)`
        - `android(action: Action<ApplicationExtension>)`
    - library
        - `isEnabled: Property<Boolean>` // false
        - `enabled(value: Boolean = true)`
        - features
            - compose
            - coroutines
            - extendedStdlib
            - kotest
            - serialization
            - toolchain
        - `configuration(name: String, action: Action<Configuration>)`
        - `sourceSet(name: String, action: Action<AndroidSourceSet>)`
        - `main(action: Action<AndroidSourceSet>)`
        - `test(action: Action<AndroidSourceSet>)`
        - `AndroidSourceSet.dependencies(action: Action<HubdleSourceSetDependencies>)`
        - `android(action: Action<LibraryExtension>)`

## Built-in Kotlin

The Android projects use the Kotlin support built into the Android Gradle plugin 9, so Hubdle
applies only `com.android.library` or `com.android.application`, never
`org.jetbrains.kotlin.android`. The `kotlin` extension is the one the Android Gradle plugin adds,
and it has no Kotlin source sets:

- The sources are in the Android source sets, with the Hubdle layout: `main/kotlin`,
  `main/res`, `main/AndroidManifest.xml`, `test/kotlin`, `androidTest/kotlin`...
- The compiler options go to `kotlin { compilerOptions { } }`. The opt-ins of
  `config { languageSettings { experimentalCoroutinesApi() } }` or `optIn(...)` are added there,
  but `config { languageSettings { languageSettings { } } }` fails, as it configures the Kotlin
  source sets.
- The dependencies of a source set are added with `main { dependencies { } }`.

`compileSdkMinor` is 1 with the default `compileSdk`, 37, as the AndroidX libraries in the Hubdle
catalog need the Android 37.1 SDK. Setting another `compileSdk` sets no minor version.


## library

### Configuration

#### Basic config

```kotlin
hubdle {
    kotlin {
        android {
            library()
        }
    }
}
```

#### Advanced config

```kotlin
hubdle {
    kotlin {
        android {
            compileSdk.set(36)
            minSdk.set(26)

            library {
                isEnabled.set(true)

                features {
                    coroutines()
                    extendedStdlib()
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
}
```
