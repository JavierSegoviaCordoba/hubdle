# Changelog

## [Unreleased]

### Added

- `config { testing { parallelClasses() } }`, enabled by default, runs several JUnit Jupiter test
  classes at the same time in each process of a test task, except in `functionalTest` and
  `integrationTest`. It does nothing with JUnit 4

### Changed

### Deprecated

### Fixed

### Removed

### Updated

## [0.25.1] - 2026-12-18

### Added

- `gradle { library() }` for Gradle libraries that aren't plugins, with the JVM arguments
  `ProjectBuilder` needs in their tests

### Fixed

- Sonar analyses the test fixtures (`testFixtures`) and the test generators of the Kotlin Compiler
  Plugin DevKit (`generateTests`) as tests instead of as sources, so they are not code to cover
- `documentation { api() }` documents test source sets, test fixtures and generated tests with
  Dokka, which fails when two of them share generated sources, as the Kotlin Compiler Plugin DevKit
  tests do

## [0.25.0] - 2026-12-18

### Added

- `kotlin { multiplatform { features { roborazzi() } } }`, screenshot tests of the Compose UI with
  Roborazzi on every target it supports that the project has: the desktop JVM, Android (Robolectric
  in the host tests) and iOS. `roborazzi { targets(RoborazziTarget.Jvm) }` restricts them to some
  targets. The reference images of each target are in `screenshots/<target>`, as
  `screenshots/jvm` and `screenshots/androidHostTest`, and `check` depends on the
  `verifyRoborazzi<Target>` task of every selected target (iOS only on macOS) unless
  `roborazzi { verifyOnCheck(false) }`. It requires `compose()` and a supported target
- `gradle { testKit() }` in Kotlin Multiplatform and Kotlin Compiler DevKit projects, so the
  functional tests of a Gradle plugin can resolve a multiplatform runtime or a compiler plugin
  from the functional test repository
- `publishing { mavenCentral { isEnabled.set(false) } }` removes the Maven Central repository, so
  nothing can be published there, as `gradlePortal { isEnabled.set(false) }` does with the Gradle
  Plugin Portal
- `checkConventions` fails if a project has ABI dumps, as `api/library.api`, without
  `binaryCompatibilityValidator()`, so they are not checked
- `compileSdkMinor` in `kotlin { android { } }` and in the Kotlin Multiplatform `android { }`
  target
- The `hubdle.catalog.file` Gradle property, the path of a `hubdle` version catalog TOML file that
  the settings plugin uses instead of downloading `com.javiersc.hubdle:hubdle-version-catalog`
- `gradle { plugin { compatibility { configurationCache(); isolatedProjects() } } }` declares that
  every plugin of the project is compatible with the configuration cache and Isolated Projects, as
  the Gradle Plugin Portal shows. It applies the Gradle Plugin Compatibility plugin, so a plugin can
  override them in `gradlePlugin { }` with `compatibility { features { } }`

### Changed

- `useLatestBootstrap` in the Kotlin Compiler DevKit options is a count instead of a `Boolean`:
  `useLatestBootstrap(count = 3)` tests against the 3 latest Kotlin bootstrap builds of the newest
  base version, `useLatestBootstrap()` against the latest one, and `0`, the default, against none
- `compose()` in Kotlin Multiplatform puts the Compose resources of each source set in
  `<source set>/resources/compose`, as `common/main/resources/compose/font`, instead of
  `src/<source set>/composeResources`, and they are not packaged as plain resources too
- The Android application and library projects use the Android Gradle plugin built-in Kotlin, so
  Hubdle applies `com.android.library` or `com.android.application` without
  `org.jetbrains.kotlin.android`, the Kotlin options go to the `kotlin` extension of the Android
  Gradle plugin, and the Hubdle layout, `main/kotlin`, `test/kotlin`..., is set in the Android
  source sets
- `main`, `test` and `sourceSet` of `android { library { } }` and `android { application { } }`
  configure an `AndroidSourceSet`, and its dependencies are added with `dependencies { }`
- The default Android `compileSdk` and `targetSdk` are 37, with the new `compileSdkMinor` 1
  (Android 37.1, required by the AndroidX libraries of the Hubdle catalog), and `minSdk` is 24
- The Android `shaders` build feature is disabled by default, as in the Android Gradle plugin, as
  it needs the NDK `glslc` and every application failed without it
- `config { languageSettings { languageSettings { } } }` fails in the Android application and
  library projects, as they have no Kotlin source sets; the opt-ins go to the compiler options

### Fixed

- Maven Central and its Google mirror looked up the Kotlin builds that are only in the JetBrains
  repositories, as the IntelliJ IDEA compilers of the Kotlin Compiler Plugin DevKit
  (`2.5.0-ij263-56`) and the dev ones (`2.5.0-dev-1234`), so a Maven Central error, as
  `429 Too Many Requests`, failed the resolution before it reached the JetBrains repositories
- The `Res` class and the accessors that Compose resources generates didn't compile in Kotlin
  Multiplatform projects (`Unresolved reference 'Res'`), as the Hubdle source directories replaced
  the ones Compose adds
- The Android previews of a Kotlin Multiplatform project with `compose()` failed with
  `ClassNotFoundException: androidx.compose.ui.tooling.ComposeViewAdapter`; `compose()` adds
  `ui-tooling` to the Android runtime classpath, which is not a dependency of the library
- The Android application and library projects failed with the Android Gradle plugin 9 and Kotlin
  2.5: `org.jetbrains.kotlin.android` is not allowed with the built-in Kotlin, the Android source
  sets reject providers, and reading the Kotlin source sets of an Android project is an error
- `hubdleSettings { coverage() }` failed in the Android application and library projects, as
  Kover's `koverGenerateArtifact` reads the compiled classes without depending on the compile tasks
  ([Kotlin/kotlinx-kover#826](https://github.com/Kotlin/kotlinx-kover/issues/826)); Hubdle adds the
  dependency until Kover fixes it
- `hubdleSettings { coverage() }` failed in the Kotlin Compiler DevKit `compilerLibrary()` and
  `compilerPlugin()` projects: the Kover agent instrumented the Kotlin compiler and IntelliJ in the
  tests, which since Kotlin 2.5.0 fail with `ClassCastException: [Z cannot be cast to
  IElementType`, so `org.jetbrains.kotlin.*` and `com.intellij.*` are not instrumented; and
  `koverGenerateArtifact` read the classes of the DevKit `entryPoint` compilations without being
  ordered after them ([Kotlin/kotlinx-kover#826](https://github.com/Kotlin/kotlinx-kover/issues/826)),
  so Hubdle orders it until Kover fixes it
- The Android application `targetSdk` was not set
- `android { library { features { } } }` required `android { application() }`
- The project data generated in the Android projects is added to their Kotlin sources
- The Kotlin test dependencies don't fail when the Hubdle catalog is missing
- `hubdleSettings { buildScan { enabled(false) } }` did nothing, and the Build Scan was published
  in CI anyway
- `kopy { functions(...) }` did nothing: Kopy's `copyFunctions` was never set
- The publications to the functional test repository are not disabled in the projects without the
  tag prefix, nor fail with versions that are not semantic, as `1.0.0.1+abc`
- `jvmToolchain()` without `vendor(...)` or `implementation(...)` failed the compilation, as
  `Cannot query the value of property 'vendor'`: unset, they keep Gradle's conventions

### Removed

- Hubdle Declarative build and publication, until its migration finishes

## [0.24.0] - 2026-12-13

### Added

- `com.autonomousapps.testkit` plugin to `gradle { plugin() }`, which publishes the plugin and its
  project dependencies to a local repository before the functional tests run
- `gradle { testKit() }` for the projects that a Gradle plugin depends on
- `fixChecks` depends on the Kotlin JS and Wasm `kotlinUpgradeYarnLock` and
  `kotlinWasmUpgradeYarnLock` tasks, or on `kotlinUpgradePackageLock` and
  `kotlinWasmUpgradePackageLock` if npm is the package manager
- `versioning { calver() }` for calendar versioning, `<year>.<month>.<micro>`, with the
  `com.javiersc.calver` plugin, semver is not applied when it is enabled, and the
  `calver.tagPrefix` property chooses the projects to publish and the changelog version prefix as
  `semver.tagPrefix` does
- `hubdleSettings { coverage() }`, which enables the coverage of all projects with the Kover
  settings plugin `org.jetbrains.kotlinx.kover.aggregation`
- `checkConventions` task, registered if the `hubdle.check.conventions` Gradle property is `true`,
  which the `check` and `tests` tasks depend on, and fails if a `kotlin` or `java` directory with
  files is not in any source set

### Changed

- Dokka is applied to every project, with its source sets suppressed unless `api()` is enabled, so
  the root project aggregates every subproject without accessing them, to be compatible with Gradle
  Isolated Projects
- The Kotlin format line endings to `LF` (`LineEnding.UNIX`) instead of the ones from the Git
  attributes
- `binaryCompatibilityValidator` uses the Kotlin Gradle plugin ABI validation instead of the
  `org.jetbrains.kotlinx.binary-compatibility-validator` plugin, it must be enabled on each Kotlin
  project instead of only the root project, `fixChecks` depends on `updateKotlinAbi` and the
  `apiValidation` function is replaced by `abiValidation`
- The `checkApi` and `dumpApi` pre-commits to `checkKotlinAbi` and `updateKotlinAbi`
- The root `tests` task depends on the aggregated Kover reports, `build/reports/kover/html` and
  `build/reports/kover/report.xml`, and Sonar imports that XML report with
  `sonar.coverage.jacoco.aggregateXmlReportPaths` in the root project if the coverage is enabled
- The `testIntegration` and `testFunctional` source sets, their directories and their functions to
  `integrationTest` and `functionalTest`, as the Gradle conventions, so the Gradle TestKit
  `functionalTest` source set uses the `functionalTest` directory, and Kover excludes them from the
  coverage
- `addChangelogItem --renovateCommitTable` reads the latest Renovate commit with the Git CLI instead
  of JGit, so Hubdle does not depend on JGit

### Fixed

- `integrationTest` and `functionalTest` realizing every task of the project when resolving that
  they must run after `test`
- test tasks realized during the configuration by the `kotlin-test` JVM dependency
- `testIntegration` source set and `integrationTest` task depending on `testFunctional` being
  enabled
- configuration cache incompatibilities: `addChangelogItem` using `Task.project` at execution
  time, and the `checkFormat`, `applyFormat` and `fixChecks` entries being discarded after writing
  into the `build` directory or editing a Kotlin file, as Spotless walked the format targets at
  configuration time to compute the line endings from the Git attributes
- `buildSite` writing the API docs into a directory named after the `projectVersion` property
  instead of its value
- `addChangelogItem --renovateCommitTable` not finding the Git directory in Git worktrees
- `checkIsSemver` reading the tasks of every project from the task graph, which is not compatible
  with Gradle Isolated Projects
- the properties files lookup accessing the parent projects, which is not compatible with Gradle
  Isolated Projects

### Removed

- `pluginUnderTestDependencies`, `pluginUnderTestExternalDependencies` and `pluginUnderTestProjects`
- `config { coverage() }`, the `org.jetbrains.kotlinx.kover` plugin per project, the `koverReport`
  task, and the Kover reports merge in the root project, which was not compatible with the Gradle
  Isolated Projects
- The `build` and `.gradle` Kotlin format excludes, as the default includes only cover the source
  set directories
- `checkApi` and `dumpApi` tasks, use `checkKotlinAbi` and `updateKotlinAbi` instead
- `org.jetbrains.kotlinx.binary-compatibility-validator` plugin from the version catalog
- `testDependsOnPublishToMavenLocalTestFrom`, which was not compatible with the Gradle Isolated
  Projects, use `gradle { testKit() }` in the projects that a Gradle plugin depends on instead

### Updated

- `com.autonomousapps.testkit` -> `0.21`
- `com.javiersc.gradle:gradle-extensions` -> `1.0.0-alpha.36`

## [0.23.0] - 2026-12-05

### Added

- Google's Maven Central mirror before Maven Central in the settings repositories, with the region
  based on the system time zone (`us`, `eu` or `asia`), disabled with the
  `hubdle.repositories.google.mavenCentral` boolean property and with the region overridden by the
  `hubdle.repositories.google.mavenCentral.region` property
- `pluginId` and `generatedClassesPackage` to the DevKit extensions, and `classLoaderId` to
  `compilerPlugin`

### Changed

- The default `maxParallelForks` of the test tasks, based on the available processors and memory,
  up to 4

### Removed

- `pluginPackage` from the DevKit extensions, replaced by `pluginId`
- `com.javiersc.kotlin:kotlin-reflect` from the `hubdle` catalog, the artifact doesn't exist

## [0.22.0] - 2026-12-04

### Added

- `kotlin { compilerLibrary { } }` and `kotlin { compilerPlugin { } }`, built with the Kotlin
  Compiler Plugin DevKit, with the DevKit source sets mapped to Hubdle's layout
- `gradle { plugin { compilerPluginDevKit { } } }`, to build the Gradle plugin of a Kotlin compiler
  plugin with the Kotlin Compiler Plugin DevKit, with the functional tests in `testFunctional/kotlin`
- Kotlin version options to the DevKit extensions: `cliVersions` (with `betaAndRc`),
  `testAgainst`, `useLatestDev`, `useLatestBootstrap`, `defaultTestVersion` and `companionLibrary`
- `generateTests`, `generateTestsClass` and `versionHierarchy` to the DevKit extensions
- `deleteCompilerTextTestFiles` task to `compilerLibrary` and `compilerPlugin`, which deletes the
  dumps, classified ones included, of every DevKit test data directory
- `hubdle.kotlin.compiler.plugin.devkit` Gradle property to apply the Kotlin Compiler Plugin DevKit
  settings plugin
- `config { testing { sharedTestKitDir() } }`, enabled by default, so every test task shares the
  Gradle TestKit directory `<Gradle user home>/testkit`

### Changed

- detekt `PackageNaming` allows `_` in package names, as in `_internal`

### Removed

- Kotlin JVM `compiler` feature (`kotlin { jvm { features { compiler { } } } }`), replaced by
  `kotlin { compilerPlugin { } }` and `kotlin { compilerLibrary { } }`

## [0.21.0] - 2026-12-03

### Fixed

- JetBrains Kotlin bootstrap, Kotlin dev and Compose dev repositories URLs

### Removed

- `macosX64`, `tvosX64`, `watchosArm32` and `watchosX64` targets

### Updated

- dependencies

## [0.20.1] - 2026-12-03

### Updated

- dependencies

## [0.20.0] - 2026-09-13

### Added

- `kotlin-reflect` dependency to Kotlin Compiler plugin feature

## [0.19.2] - 2026-06-18

### Updated

- dependencies

## [0.19.1] - 2026-06-16

### Updated

- dependencies

## [0.19.0] - 2026-06-03

### Updated

- dependencies

## [0.18.2] - 2026-05-01

### Updated

- dependencies

## [0.18.1] - 2026-02-06

### Updated

- dependencies

## [0.18.0] - 2025-12-16

### Updated

- Kotlin to 2.3.0

## [0.17.1] - 2025-12-09

### Fixed

- IntelliJ plugin signing configuration

## [0.17.0] - 2025-12-09

### Changed

- Detekt configuration to support version 2
- IntelliJ plugin configuration to support version 2

## [0.16.0] - 2025-10-25

### Added

- `deleteCompilerTextTestFiles` task to Compiler plugin feature

### Changed

- Java version upgraded to 17

## [0.15.0] - 2025-08-17

### Added

- Gradle 9.0 support

### Updated

- dependencies

## [0.14.2] - 2025-08-16

### Fixed

- crash when mutating a configuration to remove duplicated artifacts in a publication

### Removed

- removing duplicated artifacts when publicating a Gradle plugin
- Spotless using predeclared dependencies

## [0.14.1] - 2025-08-16

### Fixed

- `functionalTest` and `integrationTest` configurations
- JVM version not applied totally via `jvmVersion`

## [0.14.0] - 2025-07-05

### Changed

- Gradle feature to its own `gradle` dsl outside of `kotlin` or `java`

### Fixed

- Gradle plugin feature crashing due to missing `maven-publish` plugin

### Updated

- dependencies

## [0.13.0] - 2025-06-19

### Fixed

- issues setting the `JvmTarget`

## [0.12.0] - 2025-06-18

### Added

- Vanniktech Maven Publish Gradle plugin

### Removed

- Nexus plugin

## [0.11.0] - 2025-06-15

### Added

- `hubdle::config::languageSettings::enableLanguageFeatures`

### Removed

- `kotlin::*::features::contextReceivers`

### Updated

- dependencies

## [0.10.0] - 2025-06-15

### Changed

- Nexus extension to use the new Maven Central urls by default

## [0.9.1] - 2025-06-14

### Updated

- dependencies

## [0.9.0] - 2025-03-20

### Updated

- dependencies

## [0.8.7] - 2025-02-24

### Fixed

- JetBrains Kotlin test jvm dependencies added to non jvm source sets

## [0.8.6] - 2025-02-23

### Added

- `com.javiersc.kotlin:kotlin-test` assertions to Kotlin Power Assert
- `hubdle.repositories.jetbrains.compose.dev` boolean properties
- `hubdle.repositories.jetbrains.kotlin.bootstrap` boolean properties
- `hubdle.repositories.jetbrains.kotlin.dev` boolean properties
- `hubdle.repositories.sonatype.snapshots` boolean properties
- `hubdle.repositories.mavenLocal` boolean properties

### Fixed

- `kotlin-test` not added to Test Fixtures source set

## [0.8.5] - 2025-02-22

### Added

- `com.javiersc.kotlin:kotlin-test` dependency

## [0.8.4] - 2025-02-19

### Changed

- Kotest disabled by default

### Fixed

- `kotlin` source set in `JavaPluginExtension` with Kotlin 2.1.20-RC+

## [0.8.3] - 2025-02-11

### Added

- `WAsm > JS > browser` target
- `WAsm > JS > d8` target
- `WAsm > JS > nodejs` target
- `WAsm > WAsi > nodejs` target

### Changed

- `wasm` extension now has `js` and `wasi` extensions

### Fixed

- Power Assert adding non-test source sets

### Removed

- Top level `wasmJs` extension inside `multiplatform` extension

## [0.8.2] - 2025-01-27

### Added

- Kotlin Power Assert feature

## [0.8.1] - 2024-11-28

### Changed

- `compileSdk` to `35`
- `targetSdk` to `35`

## [0.8.0] - 2024-11-27

### Updated

- dependencies

## [0.7.18] - 2024-10-13

### Fixed

- Sonar crash `File can't be indexed twice`

## [0.7.17] - 2024-10-13

### Fixed

- Kotlin configuration on Sonar

## [0.7.16] - 2024-10-12

### Fixed

- Sonar task crashes

## [0.7.15] - 2024-10-12

### Changed

- `ValidatePlugins::enableStricterValidation` to `true`

### Fixed

- Sonar is missing some Kotlin directories

## [0.7.14] - 2024-10-10

### Updated

- dependencies

## [0.7.13] - 2024-10-09

### Added

- `HubdleConfigPublishingGradlePortalExtension` to disable publishing to Gradle portal

### Updated

- dependencies

## [0.7.12] - 2024-09-26

### Fixed

- setting incorrect `manifest` path

## [0.7.11] - 2024-09-09

### Changed

- Settings plugin to make it more compatible with project isolation

### Fixed

- `project services has been closed` crash with Gradle 8.10.1

## [0.7.10] - 2024-09-02

### Fixed

- sonar indexed twice the same file

## [0.7.9] - 2024-09-02

### Added

- generate additional data configuration
- build konfig feature
- Atomicfu feature

### Changed

- Kotlin Multiplatform to use `applyDefaultHierarchyTemplate()`

### Fixed

- coverage excluded source sets

## [0.7.8] - 2024-08-29

### Added

- Kotlin test source sets to excludes source sets in Kover setup
- `testIntegration` to excludes source sets in Kover setup
- `testFunctional` to excludes source sets in Kover setup

## [0.7.7] - 2024-08-22

### Updated

- dependencies

## [0.7.6] - 2024-08-17

### Changed

- `PluginId` visibility to `public`
- `Semver` implementation to use `pluginManager::withPlugin`

### Fixed

- task with name `patchChangelog` not found
- task with name `dokkaHtmlMultiModule` not found

## [0.7.5] - 2024-08-15

### Fixed

- `mapVersion` signature

## [0.7.4] - 2024-08-15

### Updated

- dependencies

## [0.7.3] - 2024-08-15

### Updated

- dependencies

## [0.7.2] - 2024-08-03

### Fixed

- source sets configuration being too late

## [0.7.1] - 2024-07-25

### Updated

- Hubdle catalog

## [0.7.0] - 2024-05-30

### Updated

- Kotlin to 2.0.0

## [0.6.8] - 2024-04-19

### Changed

- JetBrains compiler to Android compiler in `HubdleKotlinComposeFeatureExtension`

### Fixed

- `buildScan::publishAlways` is incompatible with configuration cache

## [0.6.7] - 2024-04-18

### Changed

- `com.gradle.enterprise:com.gradle.enterprise.gradle.plugin -> com.gradle:com.gradle.develocity-gradle-plugin`
- allow publishing with non Kotlin dev versions

## [0.6.6] - 2024-04-09

### Updated

- dependencies

## [0.6.5] - 2024-03-28

### Added

- build directory to `sonar.exclusions` property

## [0.6.4] - 2024-03-26

### Added

- `org.jetbrains.kotlin.ir.symbols.UnsafeDuringIrConstructionAPI` opt in Compiler feature 

### Fixed

- `AddChangelogItemTask` fails if there is no version in the changelog

### Removed

- priorities

## [0.6.3] - 2024-02-13

### Added

- `withPlugin` function to `hubdle`
- `withPlugins` function to `hubdle`
- `generate` lifecycle task

### Changed

- Compiler tasks dependencies
- Android version to be not `strictly`
- Kotlin version to be not `strictly`

### Fixed

- `MergeChangelogTask` adds the same updated dependency multiple times with different versions

## [0.6.2] - 2024-02-05

### Changed

- tag prefix to `p` for Hubdle Gradle plugin

### Fixed

- `generateProjectData` task not being wired with the Kotlin source set

## [0.6.1] - 2024-02-04

### Fixed

- accessing to `publishPlugins` when it is not registered

## [0.6.0] - 2024-02-04

### Added

- `tests` task to run all `Test` tasks
- `fixChecks` task
- `applyFormat` depends on `fixChecks` task
- `dumpApi` depends on `fixChecks` task

### Removed

- `allTests` task

[Unreleased]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.25.1...HEAD

[0.25.1]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.25.0...p0.25.1

[0.25.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.24.0...p0.25.0

[0.24.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.23.0...p0.24.0

[0.23.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.22.0...p0.23.0

[0.22.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.21.0...p0.22.0

[0.21.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.20.1...p0.21.0

[0.20.1]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.20.0...p0.20.1

[0.20.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.19.2...p0.20.0

[0.19.2]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.19.1...p0.19.2

[0.19.1]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.19.0...p0.19.1

[0.19.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.18.2...p0.19.0

[0.18.2]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.18.1...p0.18.2

[0.18.1]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.18.0...p0.18.1

[0.18.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.17.1...p0.18.0

[0.17.1]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.17.0...p0.17.1

[0.17.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.16.0...p0.17.0

[0.16.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.15.0...p0.16.0

[0.15.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.14.2...p0.15.0

[0.14.2]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.14.1...p0.14.2

[0.14.1]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.14.0...p0.14.1

[0.14.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.13.0...p0.14.0

[0.13.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.12.0...p0.13.0

[0.12.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.11.0...p0.12.0

[0.11.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.10.0...p0.11.0

[0.10.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.9.1...p0.10.0

[0.9.1]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.9.0...p0.9.1

[0.9.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.8.7...p0.9.0

[0.8.7]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.8.6...p0.8.7

[0.8.6]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.8.5...p0.8.6

[0.8.5]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.8.4...p0.8.5

[0.8.4]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.8.3...p0.8.4

[0.8.3]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.8.2...p0.8.3

[0.8.2]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.8.1...p0.8.2

[0.8.1]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.8.0...p0.8.1

[0.8.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.18...p0.8.0

[0.7.18]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.17...p0.7.18

[0.7.17]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.16...p0.7.17

[0.7.16]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.15...p0.7.16

[0.7.15]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.14...p0.7.15

[0.7.14]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.13...p0.7.14

[0.7.13]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.12...p0.7.13

[0.7.12]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.11...p0.7.12

[0.7.11]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.10...p0.7.11

[0.7.10]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.9...p0.7.10

[0.7.9]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.8...p0.7.9

[0.7.8]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.7...p0.7.8

[0.7.7]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.6...p0.7.7

[0.7.6]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.5...p0.7.6

[0.7.5]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.4...p0.7.5

[0.7.4]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.3...p0.7.4

[0.7.3]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.2...p0.7.3

[0.7.2]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.1...p0.7.2

[0.7.1]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.7.0...p0.7.1

[0.7.0]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.6.8...p0.7.0

[0.6.8]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.6.7...p0.6.8

[0.6.7]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.6.6...p0.6.7

[0.6.6]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.6.5...p0.6.6

[0.6.5]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.6.4...p0.6.5

[0.6.4]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.6.3...p0.6.4

[0.6.3]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.6.2...p0.6.3

[0.6.2]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.6.1...p0.6.2

[0.6.1]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.6.0...p0.6.1

[0.6.0]: https://github.com/JavierSegoviaCordoba/hubdle/commits/p0.6.0
