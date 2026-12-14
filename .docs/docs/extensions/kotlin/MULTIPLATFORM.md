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
        - penpot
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

### Compose theme from Penpot

`features { penpot() }` generates a Compose theme from the design tokens of a
[Penpot](https://penpot.app) file. It requires `compose()`, and adds the Compose runtime,
foundation and ui libraries the theme uses.

```kotlin
hubdle {
    kotlin {
        multiplatform {
            features {
                compose()
                penpot {
                    fileId("c6001e88-639f-8114-8008-4a9ffa926d72")
                    packageName("com.example.design")
                    name("Example")
                }
            }

            jvm()
        }
    }
}
```

```kotlin
ExampleTheme { // mode = Light or Dark, from the system by default
    Box(Modifier.background(ExampleTheme.color.surface).padding(ExampleTheme.space.md)) {
        Text("Hello", style = ExampleTheme.type.body, color = ExampleTheme.color.onSurface)
    }
}
```

| Task                    | What it does                                                                   |
|-------------------------|--------------------------------------------------------------------------------|
| `updatePenpotTokens`    | downloads the tokens to `common/main/penpot/tokens.json`, run by `fixChecks`   |
| `checkPenpotTokens`     | fails if the tokens in Penpot differ from the committed file, run by `check`   |
| `generatePenpotTokens`  | writes the theme to `build`, before Kotlin compiles and on the IDE sync        |

- The tokens are committed as DTCG JSON, so the build works without Penpot; only
  `updatePenpotTokens` and `checkPenpotTokens` need it.
- Both read a Penpot access token from `PENPOT_ACCESS_TOKEN`, an environment variable or a Gradle
  property. Without it they are skipped locally, and fail in CI.
- `checkPenpotTokens` is cached while the ETag of the Penpot file doesn't change.
- Each Penpot theme group is a parameter of the theme: the groups `Mode` (`Light`, `Dark`) and
  `Density` (`Normal`, `Compact`) give `ExampleTheme(mode = ExampleMode.Dark, density =
  ExampleDensity.Compact) { }`.
- A token name can't start with a number, as `space.4`: the generation fails until it is renamed
  in Penpot, as `space.md`.
- Tokens without a Compose type, as `textCase`, are skipped with a warning.
- The generated tokens are `private` by default; `tokenVisibility(Visibility.Public)` exposes them.

`material3()` also provides `MaterialTheme`, with the tokens matched to Material's slots by name
(`color.on-primary` is `onPrimary`, `type.display-lg` is `displayLarge`), and adds Material 3.
Tokens in a `material` group named exactly as a slot win over the ones that only look like it,
so Material can have its own values: `material.color.surface-container-low`,
`material.type.display-large` and `material.shape.extra-small` fill `surfaceContainerLow`,
`displayLarge` and `extraSmall`. Every slot of Material 3 can be filled, the fixed colors, the
emphasized text styles and the increased shapes included.

The rest are mapped by full token name:

```kotlin
penpot {
    fileId("c6001e88-639f-8114-8008-4a9ffa926d72")
    material3 {
        color("color.danger", slot = "error")
    }
}
```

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
