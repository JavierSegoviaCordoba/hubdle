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
[Roborazzi](https://github.com/takahirom/roborazzi) on the desktop JVM target. It requires
`compose()` and `jvm()`; without them it does nothing.

- applies the `io.github.takahirom.roborazzi` plugin
- adds `io.github.takahirom.roborazzi:roborazzi-compose-desktop` and
  `org.jetbrains.compose.ui:ui-test` to `jvmTest`
- keeps the reference images in `jvm/test/screenshots`, so they can be committed, and the
  comparison images in `build/outputs/roborazzi`
- resolves a relative path given to `captureRoboImage` from `jvm/test/screenshots`
  (`roborazzi.record.filePathStrategy=relativePathFromRoborazziContextOutputDirectory`), instead of
  from the project directory

```kotlin
hubdle {
    kotlin {
        multiplatform {
            features {
                compose()
                roborazzi()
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
        onRoot().captureRoboImage(filePath = "home/light.png") // jvm/test/screenshots/home/light.png
    }
}
```

| Task                  | What it does                                                      |
|-----------------------|-------------------------------------------------------------------|
| `recordRoborazziJvm`  | runs `jvmTest` and writes the reference images                    |
| `compareRoborazziJvm` | runs `jvmTest` and writes the differences to `build`, never fails |
| `verifyRoborazziJvm`  | runs `jvmTest` and fails if an image differs from its reference   |

`check`, and so `build`, depends on `verifyRoborazziJvm`, so it fails when a screenshot differs
from its reference image. To run the tests without verifying the screenshots in `check`:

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
                        outputDir.set(layout.projectDirectory.dir("screenshots"))
                    }
                }
            }

            jvm()
        }
    }
}
```
