# Kotlin Multiplatform

## Overview

- multiplatform
    - `isEnabled: Property<Boolean>` // false
    - `enabled(value: Boolean = true)`
    - features
        - multiplatformMinimumTargetPerOs
        - compose
        - coroutines
        - extendedStdlib
        - kotest
        - roborazzi
        - serialization
        - toolchain
    - common
    - android
    - androidNative
        - androidNativeArm32
        - androidNativeArm64
        - androidNativeX64
        - androidNativeX86
    - apple
        - ios
            - iosArm64
            - iosSimulatorArm64
            - iosX64
        - macos
            - macosArm64
        - tvos
            - tvosArm64
            - tvosSimulatorArm64
        - watchos
            - watchosArm64
            - watchosSimulatorArm64
    - jvm
    - jvmAndAndroid
    - js
        - browser
        - nodejs
    - linux
    - mingw
    - native
    - wasm
    - `kotlin(action: Action<KotlinMultiplatformExtension>)`

## Configuration

### Basic config

```kotlin
hubdle {
    kotlin {
        multiplatform {
            jvm()
        }
    }
}
```

### Advanced config

```kotlin
hubdle {
    kotlin {
        multiplatform {
            isEnabled.set(true)

            features {
                coroutines()
                extendedStdlib()
                jvmToolChain {
                    javaVersion(JavaVersion.VERSION_1_8)
                }
            }

            android {
                main {
                    dependencies {
                        implementation(libs.some.android.lib)
                    }
                }

                test {
                    dependencies {
                        implementation(libs.some.jvm.android.lib)
                    }
                }
            }

            common {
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

            jvm {
                main {
                    dependencies {
                        implementation(libs.some.jvm.lib)
                    }
                }

                test {
                    dependencies {
                        implementation(libs.some.jvm.test.lib)
                    }
                }
            }
        }
    }
}
```

### Compose resources and previews

With `features { compose() }`, the Compose resources of each source set are in
`<source set>/resources/compose`, as `common/main/resources/compose/font/manrope_regular.ttf`,
and the code uses them through the generated `Res` class, as `Res.font.manrope_regular`. Compose
packages them, so they are not packaged as plain resources too.

```kotlin
hubdle {
    kotlin {
        multiplatform {
            features {
                compose()
            }

            common {
                main {
                    dependencies {
                        implementation(libs.jetbrains.compose.components.resources)
                    }
                }
            }
        }
    }
}
```

With an Android target, `compose()` adds `ui-tooling` to the Android runtime classpath, as the
Android previews of a `@Preview` render with it. It is not a dependency of the library.

### Screenshot tests with Roborazzi

`features { roborazzi() }` takes screenshot tests of the Compose UI with
[Roborazzi](https://github.com/takahirom/roborazzi) on every target Roborazzi supports that the
project has: the desktop JVM (`jvm()`), Android (`android()`) and iOS (`ios { }`, experimental in
Roborazzi). It requires `compose()` and at least one of those targets; without them it does
nothing.

- applies the `io.github.takahirom.roborazzi` plugin
- adds the test dependencies of each target:

| Target  | Source set        | Dependencies                                                                                                      |
|---------|-------------------|-------------------------------------------------------------------------------------------------------------------|
| JVM     | `jvmTest`         | `roborazzi-compose-desktop`, `org.jetbrains.compose.ui:ui-test`                                                   |
| Android | `androidHostTest` | `roborazzi-compose`, `org.robolectric:robolectric`, `androidx.compose.ui:ui-test-junit4`, `ui-test-manifest`      |
| iOS     | `iosTest`         | `roborazzi-compose-ios`, `org.jetbrains.compose.ui:ui-test`                                                       |

- enables the Android host tests with Android resources, which Robolectric needs
  (`withHostTest { isIncludeAndroidResources = true }`)
- keeps the reference images of each target in its own directory, `screenshots/<target>`, so they
  can be committed, and the comparison images in `build/outputs/roborazzi/<target>`
- resolves a relative path given to `captureRoboImage` from the directory of its target
  (`roborazzi.record.filePathStrategy=relativePathFromRoborazziContextOutputDirectory` on the JVM
  and Android; on iOS Roborazzi always does it), instead of from the project directory

Roborazzi has a single output directory per project, so the reference images of each target are in
a subdirectory of `screenshots`, named as the Roborazzi tasks of the target (Roborazzi's
`separateOutputDirs`). The targets render differently, so each one keeps its own images, and the
tests of several targets can run in the same build.

```kotlin
hubdle {
    kotlin {
        multiplatform {
            features {
                compose()
                roborazzi()
            }

            android()
            apple {
                ios { //
                    iosSimulatorArm64()
                }
            }
            jvm()
        }
    }
}
```

```kotlin
// jvm/test/kotlin/com/example/HomeScreenshotTest.kt
@OptIn(ExperimentalTestApi::class)
class HomeScreenshotTest {

    @Test
    fun home() = runDesktopComposeUiTest {
        setContent { Home() }
        onRoot().captureRoboImage(filePath = "home/light.png") // screenshots/jvm/home/light.png
    }
}
```

```kotlin
// android/hostTest/kotlin/com/example/HomeScreenshotTest.kt
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class HomeScreenshotTest {

    @Test
    fun home() {
        captureRoboImage(filePath = "home/light.png") { Home() } // screenshots/androidHostTest/home/light.png
    }
}
```

| Target  | Reference images                | Tasks                                                                                           |
|---------|---------------------------------|-------------------------------------------------------------------------------------------------|
| JVM     | `screenshots/jvm`               | `recordRoborazziJvm`, `compareRoborazziJvm`, `verifyRoborazziJvm`                               |
| Android | `screenshots/androidHostTest`   | `recordRoborazziAndroidHostTest`, `compareRoborazziAndroidHostTest`, `verifyRoborazziAndroidHostTest` |
| iOS     | `screenshots/iosSimulatorArm64` | `recordRoborazziIosSimulatorArm64`, `compareRoborazziIosSimulatorArm64`, `verifyRoborazziIosSimulatorArm64` |

`record` runs the tests and writes the reference images, `compare` writes the differences to
`build` and never fails, and `verify` fails if an image differs from its reference. iOS has a set of
tasks per target with tests (`iosSimulatorArm64`, `iosX64`).

`targets(...)` restricts the screenshot tests to some targets. Only the desktop JVM:

```kotlin
hubdle {
    kotlin {
        multiplatform {
            features {
                compose()
                roborazzi { //
                    targets(RoborazziTarget.Jvm)
                }
            }

            android()
            jvm()
        }
    }
}
```

Several targets are passed at once, as `targets(RoborazziTarget.Jvm, RoborazziTarget.Android)`. The
Android host tests, the Android dependencies and `verifyRoborazziAndroidHostTest` are not added when
Android is not selected. `RoborazziTarget` is in the
`com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features` package.

`check`, and so `build`, depends on the `verifyRoborazzi<Target>` task of every selected target, so
it fails when a screenshot differs from its reference image. The iOS tests only run on macOS, so on
other hosts `check` doesn't verify the iOS screenshots. To run the tests without verifying the
screenshots in `check`:

```kotlin
hubdle {
    kotlin {
        multiplatform {
            features {
                compose()
                roborazzi { //
                    verifyOnCheck(false)
                }
            }

            jvm()
        }
    }
}
```

The Roborazzi extension is configured with `roborazzi { }`:

```kotlin
hubdle {
    kotlin {
        multiplatform {
            features {
                compose()
                roborazzi {
                    roborazzi { //
                        outputDir.set(layout.projectDirectory.dir("images"))
                    }
                }
            }

            jvm()
        }
    }
}
```
