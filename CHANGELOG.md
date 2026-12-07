# Changelog

## [Unreleased]

### Added

- `retry { maxRetries, maxFailures, failOnPassedAfterRetry, includeClasses, excludeClasses,
  includeAnnotationClasses, excludeAnnotationClasses }` to the Hubdle Declarative `testing` feature
- `intellij { plugin { ... } }` to the Hubdle Declarative `java.features` feature
- `application { mainClass }` to the Hubdle Declarative `java.features` feature
- `features { jvmVersion, jvmToolchain }` to the Hubdle Declarative `java` feature
- `versionCatalog { version, replaceVersions, replaceStrictVersions }` to the Hubdle Declarative
  `settings` feature
- `buildScan { publishAlways }` to the Hubdle Declarative `settings` feature
- `settings { hubdle { autoInclude { includes, excludes, includedBuilds, excludedBuilds } } }`
  to Hubdle Declarative
- `java { }` to Hubdle Declarative, with the Hubdle layout
- `gradle { versionCatalogs { toml } }` to Hubdle Declarative, published by the
  `publishing` feature
- `compilerPluginDevKit { compilerPlugin, cliVersions, testAgainst, useLatestDev,
  useLatestBootstrap, defaultTestVersion, companionLibraries, pluginId, generatedClassesPackage }`
  to the Hubdle Declarative `kotlin.gradlePlugin` feature, built with the Kotlin Compiler Plugin
  DevKit
- `gradlePlugin { extendedGradle, plugins, features, main, test, testFixtures, testFunctional,
  testIntegration }` and `gradleLibrary { features, main, test, testFixtures, testIntegration }` to
  the Hubdle Declarative `kotlin` feature, with the Gradle TestKit plugin for the functional tests
- `compilerPlugin { }` and `compilerLibrary { }` to the Hubdle Declarative `kotlin` feature, built
  with the Kotlin Compiler Plugin DevKit, and the `deleteCompilerTextTestFiles` task
- `features { jvmVersion, jvmToolchain, buildFeatures { aidl, buildConfig, compose, resValues,
  shaders, viewBinding } }` to the Hubdle Declarative `kotlin.android` feature, enabled by default
- `application { applicationId, versionCode, versionName, main, test }` to the Hubdle Declarative
  `kotlin.android` feature
- `android { namespace, minSdk, compileSdk, library { main, test } }` to the Hubdle Declarative
  `kotlin` feature, published by the `publishing` feature
- `minimumTargetPerOs` to the Hubdle Declarative `kotlin.multiplatform` feature
- `android { namespace, minSdk, compileSdk, main, test }` and `jvmAndAndroid { }` to the Hubdle
  Declarative `kotlin.multiplatform` feature; Hubdle Declarative depends on the Android Gradle Plugin,
  so the Google Maven repository must be in `pluginManagement`
- `linux { }`, `mingw { }` and `native { allEnabled, main, test }` to the Hubdle Declarative
  `kotlin.multiplatform` feature, without the Android Native targets because they are deprecated in
  Kotlin 2.5
- `apple { allEnabled, main, test, ios { }, macos { }, tvos { }, watchos { } }` to the Hubdle
  Declarative `kotlin.multiplatform` feature
- `wasm { main, test, js { browser, d8, nodejs, main, test }, wasi { wasmtime, main, test } }` to the
  Hubdle Declarative `kotlin.multiplatform` feature
- `js { browser, nodejs, main, test }` to the Hubdle Declarative `kotlin.multiplatform` feature
- `jvm { main, test }` to the Hubdle Declarative `kotlin.multiplatform` feature
- `multiplatform { common { main, test } }` to the Hubdle Declarative `kotlin` feature, `common`
  enabled by default
- `intellij { plugin { sinceBuild, version, token, jetbrainsMarketplaceCertificateChain,
  jetbrainsMarketplaceKey, jetbrainsMarketplaceKeyPassphrase } }` to the Hubdle Declarative
  `kotlin.jvm.features` feature
- `application { mainClass }` to the Hubdle Declarative `kotlin.jvm.features` feature
- `sqlDelight { databases }` to the Hubdle Declarative `kotlin.features` feature
- `powerAssert { functions, includedSourceSets }` to the Hubdle Declarative `kotlin.features`
  feature, enabled by default
- `molecule { }` to the Hubdle Declarative `kotlin.features` feature
- `kopy { functions, visibility }` to the Hubdle Declarative `kotlin.features` feature
- `compose { }` to the Hubdle Declarative `kotlin.features` feature
- `buildKonfig { packageName, objectName, fields }` to the Hubdle Declarative `kotlin.features`
  feature
- `atomicfu { jsIrTransformation, jvmIrTransformation, nativeIrTransformation }` to the Hubdle
  Declarative `kotlin.features` feature
- `serialization { csv, flf, json }` to the Hubdle Declarative `kotlin.features` feature
- `kotest { }` to the Hubdle Declarative `kotlin.features` feature
- `extendedStdlib { }` to the Hubdle Declarative `kotlin.features` feature, enabled by default
- `features { coroutines { } }` to the Hubdle Declarative `kotlin` feature, `features` enabled by
  default
- `compilerOptions { apiVersion, languageVersion }` to the Hubdle Declarative `kotlin` feature
- `gradlePortal { }` to the Hubdle Declarative `config.publishing` feature
- `signing { gnupgKey, gnupgPassphrase, shouldSign }` to the Hubdle Declarative
  `config.publishing` feature
- `pom { name, description, url, licenseName, licenseUrl, developerId, developerName,
  developerEmail, scmUrl, scmConnection, scmDeveloperConnection }` to the Hubdle Declarative
  `config.publishing.maven` feature
- `publishing { publishNonSemver, maven { repositories } }` to the Hubdle Declarative `config`
  feature
- `testing { options, maxParallelForks, showStandardStreams, sharedTestKitDir }` to the Hubdle
  Declarative `config` feature, enabled by default
- `install { preCommits { tests, applyFormat, assemble, checkAnalysis, checkApi, checkFormat,
  dumpApi } }` to the Hubdle Declarative `config` feature
- `analysis { qodana, qodanaProjectKey, sonar }` to the Hubdle Declarative
  `config.documentation.site` feature
- `site { }` to the Hubdle Declarative `config.documentation` feature
- `badges { mainProjectName, kotlin, mavenCentral, snapshots, build, coverage, quality, techDebt }`
  to the Hubdle Declarative `config.documentation.readme` feature
- `readme { }` to the Hubdle Declarative `config.documentation` feature
- `changelog { }` to the Hubdle Declarative `config.documentation` feature
- `documentation { api { } }` to the Hubdle Declarative `config` feature
- `features { jvmVersion, jvmToolchain { javaVersion, vendor, implementation } }` to the Hubdle
  Declarative `kotlin.jvm` feature
- `binaryCompatibilityValidator { }` to the Hubdle Declarative `config` feature
- `coverage { jacoco }` to the Hubdle Declarative `config` feature
- `sonar { hostUrl, token, organization, projectKey, projectName }` to the Hubdle Declarative
  `config.analysis` feature
- `reports { md, html, sarif, xml }` to the Hubdle Declarative `config.analysis` feature
- `analysis { detekt { ignoreFailures, includes, excludes } }` to the Hubdle Declarative `config`
  feature
- `prepareKotlinIdeaImport` lifecycle task to Hubdle Declarative
- `testIntegration { }` and `testFunctional { }` to the Hubdle Declarative `kotlin.jvm` feature
- `testFixtures { }` to the Hubdle Declarative `kotlin.jvm` feature
- `main { dependencies { } }` and `test { dependencies { } }` to the Hubdle Declarative `kotlin.jvm`
  feature
- `fixChecks`, `generate` and `tests` lifecycle tasks to Hubdle Declarative
- `kotlin { jvm { } }` to Hubdle Declarative
- `format { includes, excludes, ktfmtVersion }` to the Hubdle Declarative `config` feature
- `explicitApi { mode }` to the Hubdle Declarative `config` feature
- `languageSettings { optIn }` to the Hubdle Declarative `config` feature
- `versioning { semver { tagPrefix } }` to the Hubdle Declarative `config` feature

### Changed

- Hubdle Declarative `jvmVersion` of `kotlin.jvm.features`, `kotlin.gradlePlugin.features`,
  `kotlin.gradleLibrary.features`, `java.features` and `kotlin.android.features`, and
  `jvmToolchain.javaVersion`, default to `17` instead of `8`
- Hubdle Declarative `config` features and `kotlin.features`, except `buildKonfig`, to apply to the
  `kotlin.android.library` feature
- Hubdle Declarative `testing` `options` to default to `:junit` in Android projects
- Hubdle Declarative `powerAssert` to add `kotlin-power-assert-runtime` with the Kotlin core
  libraries version
- Hubdle Declarative `reports` to be a child of `config.analysis.detekt`
- Hubdle Declarative `analysis` to enable `detekt`, its `reports` and `sonar` by default
- Hubdle Declarative `kotlin.jvm.features` to be enabled by default, so `jvmVersion` defaults to `8`
- Hubdle Declarative `changelog`, `badges` and `site.analysis` to read the `pom` `scmUrl` and the
  `sonar` `projectKey`

### Deprecated

### Fixed

- `testIntegration` source set and `integrationTest` task depending on `testFunctional` being
  enabled

### Removed

### Updated

- Gradle to the XDL EAP `9.10.0-branch-xdclRelease-20261129174504+0000`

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

[Unreleased]: https://github.com/JavierSegoviaCordoba/hubdle/compare/p0.23.0...HEAD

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
