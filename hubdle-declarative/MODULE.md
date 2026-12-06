# Module hubdle-declarative-gradle

# Hubdle Declarative

Hubdle conventions written with Gradle XDL. Every feature is disabled until its block is written.

## Usage

```
// settings.gradle.xdl
settings {
  pluginManagement {
    repositories [:gradlePluginPortal, :mavenCentral, "https://dl.google.com/dl/android/maven2"]
  }
  plugins [
    { id "com.javiersc.hubdle.declarative", version "$version" }
  ]
}
```

Hubdle Declarative depends on the Android Gradle Plugin, which is published in the Google Maven
repository.

```
// build.gradle.xdl
hubdle {
  enabled PropertyOrEnvironmentVariable { property "hubdle.enabled" }
}
```

A feature is applied when its block is written. `enabled` and `loggingEnabled` accept:

- `true` or `false`
- `GradleProperty { value "name", enabled false }`
- `EnvironmentVariable { value "NAME", enabled false }`
- `PropertyOrEnvironmentVariable { property "name", variable "NAME", enabled false }`, where
  `variable` defaults to `property`

The inner `enabled` is used when the property or the variable is not found.

The `hubdle.<path>.enabled` property, for example `hubdle.enabled`, overrides `enabled`, and the
`hubdle.logging.enabled` property overrides `loggingEnabled`. Both are read as
`PropertyOrEnvironmentVariable`.

### Sources

Gradle properties are read from, in this order:

1. The command line (`-P`)
2. `ORG_GRADLE_PROJECT_` environment variables
3. `local.properties`
4. `~/.gradle/gradle.properties`
5. `gradle.properties`

Environment variables are read from the environment and then from the `.env` file.
`PropertyOrEnvironmentVariable` reads the command line, `ORG_GRADLE_PROJECT_` environment
variables, the environment, `local.properties`, `.env`, `~/.gradle/gradle.properties` and
`gradle.properties`, in this order.

`foo.bar.baz`, `FOO.BAR.BAZ`, `foo_bar_baz` and `FOO_BAR_BAZ` are the same name in every source,
and camel case words are separated by underscores in uppercase names (`mavenCentral` is
`MAVEN_CENTRAL`). The exact name wins within a source; different values for its variants fail.

### Lifecycle tasks

When `hubdle` is enabled, the `fixChecks`, `generate`, `tests` and `prepareKotlinIdeaImport` tasks
are registered. `assemble` depends on `generate`, `tests` depends on every test task and `check`
depends on `tests`. Features add the tasks that fix the checks to `fixChecks`, and the ones that
generate code to `generate` and `prepareKotlinIdeaImport`.

### Settings

```
// settings.gradle.xdl
settings {
  hubdle {
    autoInclude {
      includes ["manual"]
      excludes ["excluded"]
      includedBuilds ["../other-build"]
      excludedBuilds ["sandbox"]
    }
    buildScan {
      publishAlways EnvironmentVariable { value "CI" }
    }
    versionCatalog {
      version "0.16.0"
      replaceVersions ["jetbrains-kotlin": "2.3.0"]
      replaceStrictVersions ["android": "9.0.0"]
    }
  }
}
```

`hubdle` in the settings is read from the settings directory with the same sources and overridden
by the `hubdle.settings.enabled` property.

`autoInclude` includes every directory with a `build.gradle.xdl`, `build.gradle.kts` or
`build.gradle` file as a project, and every directory with a settings file as an included build.
Hidden directories, `gradle`, `buildSrc` and the ones starting with `build` are not scanned.
`includes` and `includedBuilds` add more, and `excludes` and `excludedBuilds` remove them.

`buildScan` applies the `com.gradle.develocity` plugin, agrees to the Gradle terms of use and
publishes a build scan on every build when `publishAlways`, `false` by default, is enabled.

`versionCatalog` registers the `hubdle` catalog from `com.javiersc.hubdle:hubdle-version-catalog`
with the required `version`, replacing the versions of `replaceVersions` and strictly the ones of
`replaceStrictVersions`, and registers every `gradle/<name>-libs.versions.toml` or
`gradle/<name>.libs.versions.toml` file as the `<name>Libs` catalog. The catalogs are available in
the projects written with the Kotlin DSL.

## Features

### Config

```
hubdle {
  config {
    group "com.example"
  }
}
```

`group` sets the project group, and it defaults to the `project.group` property.

#### Analysis

```
hubdle {
  config {
    analysis {
      detekt {
        ignoreFailures false
        includes ["**/*.kt"]
        excludes ["**/generated/**"]
      }
    }
  }
}
```

`analysis` is the parent of the analysis tools, `detekt` and `sonar`, and it applies both by
default. Each one can be disabled with `enabled false`.

`detekt` applies [detekt](https://detekt.dev) on top of its default config, with the Hubdle config
that allows underscores in package names. Its sources are the Kotlin source directories, without
the build directory, once a Kotlin plugin is applied. `ignoreFailures` defaults to `true`,
`includes` adds patterns to the default `**/*.kt` and `**/*.kts`, and `excludes` adds patterns to
`**/build/**`.

```
hubdle {
  config {
    analysis {
      detekt {
        reports {
          md false
          html false
          sarif false
          xml false
        }
      }
    }
  }
}
```

`reports` is a child of `detekt` enabled by default, and it selects the detekt reports. Every
report is generated by default: `md`
(Markdown), `html`, `sarif` and `xml` (Checkstyle).

```
hubdle {
  config {
    analysis {
      sonar {
        hostUrl "https://sonarcloud.io"
        token "token"
        organization "javiersc"
        projectKey "com.example:example"
        projectName "example"
      }
    }
  }
}
```

`sonar` applies the [Sonar](https://github.com/SonarSource/sonar-scanner-gradle) plugin. Each
value defaults to the `analysis.sonar.host.url`, `analysis.sonar.token`,
`analysis.sonar.organization`, `analysis.sonar.projectKey` and `analysis.sonar.projectName`
properties or environment variables, read as `PropertyOrEnvironmentVariable`, and `hostUrl`
defaults to `https://sonarcloud.io`. The Kotlin source directories are the sources and the tests,
the detekt Checkstyle report and the Kover XML report are imported, and the tests are excluded from
the coverage.

#### Binary compatibility validator

```
hubdle {
  config {
    binaryCompatibilityValidator {
    }
  }
}
```

`binaryCompatibilityValidator` applies the
[binary compatibility validator](https://github.com/Kotlin/binary-compatibility-validator) and it
must be written only in the root project. Every project gets the `checkApi` and `dumpApi` tasks,
which run `apiCheck` and `apiDump`, and `fixChecks` depends on every `dumpApi`. The validator reads
class files up to Java 22, so the projects must target an older JVM version, for example with
`kotlin.jvm.features.jvmVersion`.

#### Coverage

```
hubdle {
  config {
    coverage {
      jacoco "0.8.14"
    }
  }
}
```

`coverage` applies [Kover](https://github.com/Kotlin/kotlinx-kover), without the test source sets,
and writes the total HTML report to `build/reports/kover/html` and the XML one to
`build/reports/kover/xml/report.xml`. It registers `koverReport`, which generates both, and
`tests` depends on it. The root project report merges the projects with `coverage`. `jacoco` sets
the JaCoCo version to measure the coverage with JaCoCo instead of the Kover engine.

#### Documentation

```
hubdle {
  config {
    documentation {
      api {
      }
    }
  }
}
```

`documentation` is the parent of the documentation features and it does not configure anything.

`api` applies [Dokka](https://github.com/Kotlin/dokka) and includes the `MODULE.md` and
`README.md` files of the project, when they exist, in every Dokka source set. The Dokka of every
subproject with `api` is merged into the root project Dokka when the root project has `api`.

```
hubdle {
  config {
    documentation {
      changelog {
      }
    }
  }
}
```

`changelog` applies the [changelog](https://github.com/JetBrains/gradle-changelog-plugin) plugin
with the `Added`, `Changed`, `Deprecated`, `Fixed`, `Removed` and `Updated` groups, the
`pom` `scmUrl`, or the `pom.scm.url` property or environment variable, as the repository URL and
the semver tag prefix as
the version prefix. It registers `addChangelogItem`, which adds items to the unreleased version
(`--added`, `--changed`, `--deprecated`, `--removed`, `--fixed`, `--updated`, and the Renovate
updates with `--renovate`, `--renovatePath` or `--renovateCommitTable`), `mergeChangelog`, which
merges the pre-release versions into their final version, `applyFormatChangelog`, which formats
`CHANGELOG.md` after the changelog tasks, and `generateChangelogHtml`, which writes the HTML of the
current version, published by the `generatedChangelogHtml` configuration. The changelog tasks run
only in the projects whose semver tag prefix is the `semver.tagPrefix` property, or in every project
without semver.

```
hubdle {
  config {
    documentation {
      readme {
      }
    }
  }
}
```

`readme` is the parent of the README features and it does not configure anything.

```
hubdle {
  config {
    documentation {
      readme {
        badges {
          mainProjectName "example-core"
          kotlin true
          mavenCentral true
          snapshots true
          build true
          coverage true
          quality true
          techDebt true
        }
      }
    }
  }
}
```

`badges` registers `writeReadmeBadges`, which writes the Kotlin version, Maven Central, snapshots,
GitHub Actions build and SonarCloud coverage, quality and tech debt badges, all enabled by default,
above the first title of `README.md`. The artifact is the project group and `mainProjectName`, which
defaults to the `main.project.name` property or the project name, the repository is the
`pom` `scmUrl` or the `pom.scm.url` property, and the Sonar project is the `sonar` `projectKey` or
the `analysis.sonar.projectKey` property, read as `PropertyOrEnvironmentVariable`.

```
hubdle {
  config {
    documentation {
      site {
      }
    }
  }
}
```

`site` applies the [MkDocs](https://github.com/xvik/gradle-mkdocs-plugin) build plugin and it
must be written only in the root project. It registers `preBuildSite`, which writes `build/.docs`
from `.docs`, creating a default `mkdocs.yml` when it is missing, with `README.md` as the index,
`CHANGELOG.md` without the unreleased version, the API docs and the `MODULE.md` or `README.md` of
every subproject, and `buildSite`, which builds the site in `build/docs/_site` and copies the Dokka
HTML of `api` to `api/snapshot` or `api/versions/<version>`.

```
hubdle {
  config {
    documentation {
      site {
        analysis {
          qodana true
          qodanaProjectKey "AxaDsdd"
          sonar true
        }
      }
    }
  }
}
```

`analysis` adds the Qodana and Sonar links to the site navigation. It is enabled by default with
`site`, so a site without `analysis` links both. `qodanaProjectKey` defaults to the
`analysis.qodana.projectKey` property and the Sonar project is the `sonar` `projectKey` or the
`analysis.sonar.projectKey` property, read as `PropertyOrEnvironmentVariable`.

#### Explicit API

```
hubdle {
  config {
    explicitApi {
      mode :warning
    }
  }
}
```

`explicitApi` sets the explicit API mode of Kotlin once a Kotlin plugin is applied. `mode` is
`:strict` (default), `:warning` or `:disabled`.


#### Format

```
hubdle {
  config {
    format {
      includes ["main/kotlin/**/*.kt"]
      excludes ["main/kotlin/generated/**/*.kt"]
      ktfmtVersion "0.64"
    }
  }
}
```

`format` applies [Spotless](https://github.com/diffplug/spotless) to format Kotlin files with ktfmt
and registers the `checkFormat` and `applyFormat` tasks, plus `checkKotlinFormat` and
`applyKotlinFormat` once a Kotlin plugin is applied. `check` depends on `checkFormat` and
`fixChecks` depends on `applyFormat`. The Kotlin source directories are included and the build,
`.gradle` and Kotlin resource directories are excluded by default; `includes` and `excludes` add
patterns to them. `ktfmtVersion` defaults to the ktfmt version of the Hubdle catalog.

#### Install

```
hubdle {
  config {
    install {
      preCommits {
        tests true
        applyFormat true
        assemble true
        checkAnalysis true
        checkApi true
        checkFormat true
        dumpApi true
      }
    }
  }
}
```

`install` is the parent of the install features and it does not configure anything.

`preCommits` must be written only in the root project. It registers `installPreCommit`, which
depends on an `install<Command>PreCommit` task for each enabled command, all disabled by default,
and `writeFilePreCommit`, which appends `./gradlew <command>` to `.git/hooks/pre-commit`.

#### Language settings

```
hubdle {
  config {
    languageSettings {
      optIn [:experimentalStdlibApi, "org.example.SomeAnnotation"]
    }
  }
}
```

`optIn` adds the opt-in annotations to every Kotlin source set once a Kotlin plugin is applied. It
accepts annotation names and these shortcuts: `:experimentalCompilerApi`,
`:experimentalComposeUiApi`, `:experimentalContracts`, `:experimentalCoroutinesApi`,
`:experimentalFoundationApi`, `:experimentalLayoutApi`, `:experimentalMaterial3Api`,
`:experimentalMaterial3WindowSizeClassApi`, `:experimentalMetricApi`,
`:experimentalSerializationApi`, `:experimentalStdlibApi`, `:experimentalTime`, `:flowPreview`,
`:ktorInternalAPI` and `:requiresOptIn`.

#### Publishing

```
hubdle {
  config {
    publishing {
      publishNonSemver false
      maven {
        repositories [
          { name "mavenLocalBuildTest", url "build/mavenLocalBuildTest/repository" }
        ]
      }
    }
  }
}
```

`publishing` registers `checkIsSemver`, which fails when the version is not a semantic version,
unless `publishNonSemver`, which defaults to the `publishing.nonSemver` property, is `true` or the
build runs `publishToMavenLocalTest`.

`maven` applies `maven-publish` and the [Maven Publish](https://github.com/vanniktech/gradle-maven-publish-plugin)
plugin to the Kotlin projects, publishing to Maven Central, with the POM from the `pom.*`
properties. The plugin defaults activate it in every `publishing`. `repositories` adds Maven
repositories, with the URL relative to the project directory, and the `mavenLocalTest` and
`mavenLocalBuildTest` repositories get the `publishToMavenLocalTest` and
`publishToMavenLocalBuildTest` tasks. The publish tasks depend on `checkIsSemver` and run only in
the projects whose semver tag prefix is the `semver.tagPrefix` property, or in every project
without semver.

```
hubdle {
  config {
    publishing {
      maven {
        pom {
          name "Example"
          description "Example description"
          url "https://github.com/example/example"
          licenseName "The Apache License, Version 2.0"
          licenseUrl "https://www.apache.org/licenses/LICENSE-2.0.txt"
          developerId "example"
          developerName "Example"
          developerEmail "example@example.com"
          scmUrl "https://github.com/example/example"
          scmConnection "scm:git:git@github.com:example/example.git"
          scmDeveloperConnection "scm:git:git@github.com:example/example.git"
        }
      }
    }
  }
}
```

`pom` sets the POM values, and every value that is not written keeps its `pom.*` property, such as
`pom.name` or `pom.scm.developerConnection`.

```
hubdle {
  config {
    publishing {
      signing {
        gnupgKey "..."
        gnupgPassphrase "..."
        shouldSign false
      }
    }
  }
}
```

`signing` applies the `signing` plugin and signs every publication, with the in-memory GnuPG key
and passphrase, which default to the `signing.gnupg.key` and `signing.gnupg.passphrase`
properties, when the build runs a publish task that is not a Maven local one and the version is a
semantic version that is not a snapshot, or when `shouldSign`, which defaults to the
`publishing.sign` property, is `true`. The plugin defaults activate it in every `publishing`.

```
hubdle {
  config {
    publishing {
      gradlePortal {
      }
    }
  }
}
```

`gradlePortal` applies the [Plugin Publish](https://plugins.gradle.org/docs/publish-plugin) plugin
to the projects with `java-gradle-plugin`, and `publishPlugins` depends on `checkIsSemver` and runs
only in the projects whose semver tag prefix is the `semver.tagPrefix` property, or in every
project without semver. The plugin defaults activate it in every `publishing`.

#### Testing

```
hubdle {
  config {
    testing {
      options :junitPlatform
      maxParallelForks 2
      showStandardStreams true
      sharedTestKitDir true
      retry {
        maxRetries 2
        maxFailures 10
        failOnPassedAfterRetry false
        includeClasses ["com.example.*"]
        excludeClasses ["com.example.StableTest"]
        includeAnnotationClasses ["com.example.Flaky"]
        excludeAnnotationClasses ["com.example.Stable"]
      }
    }
  }
}
```

`testing` applies the [test logger](https://github.com/radarsh/gradle-test-logger-plugin) plugin
and configures every `Test` task with the test framework (`:junit`, `:junitPlatform` or `:testNG`,
which defaults to `:junit` in Android projects and to `:junitPlatform` in the rest),
the max parallel forks, which defaults to a value computed from the processors and the memory, the
standard streams and a TestKit directory shared through the Gradle user home. The plugin defaults
activate it in every `config`, so a project with `config` and without `testing` gets the defaults,
unless `testing { enabled false }` or the `hubdle.config.testing.enabled` property is `false`.

`retry` configures the Develocity test retry of every `Test` task, so it needs the Develocity plugin,
which `settings { hubdle { buildScan { } } }` applies. The arbitrary `test { }` action of Hubdle
cannot be written in XDL.

#### Versioning

```
hubdle {
  config {
    versioning {
      semver {
        tagPrefix "v"
      }
    }
  }
}
```

`semver` applies the [semver](https://github.com/JavierSegoviaCordoba/semver-gradle-plugin)
plugin with `tagPrefix`, which defaults to the `semver.tagPrefix` property in the root project and
to an empty string in the rest.

### Gradle

```
hubdle {
  gradle {
  }
}
```

`gradle` is the parent of the Gradle features. Gradle plugins and the libraries they depend on are
Kotlin projects: `kotlin { gradlePlugin { } }` and `kotlin { gradleLibrary { } }`.

#### Version catalogs

```
hubdle {
  gradle {
    versionCatalogs {
      toml "gradle/libs.versions.toml"
    }
  }
}
```

`versionCatalogs` applies the `version-catalog` plugin with the catalog from `toml`, a path relative
to the project, and `publishing` publishes it.

### Java

```
hubdle {
  java {
  }
}
```

`java` applies the `java` plugin with the Hubdle layout: the Java sources of a source set live in
`<sourceSet>/java` and its resources in `<sourceSet>/resources`, plus `build/generated/<sourceSet>`.

```
hubdle {
  java {
    features {
      jvmVersion 21
      jvmToolchain {
        javaVersion 21
        vendor :adoptium
        implementation :vendorSpecific
      }
    }
  }
}
```

`features` is enabled by default. `jvmVersion`, `17` by default, sets the Java source and target
compatibility. When `jvmToolchain` is written and enabled, the Java toolchain is used instead.

```
hubdle {
  java {
    features {
      application {
        mainClass "com.example.Main"
      }
    }
  }
}
```

`application` applies the Gradle Application plugin with `mainClass`, like the Kotlin JVM one.

```
hubdle {
  java {
    features {
      intellij {
        plugin {
          sinceBuild "253"
          version "2025.3"
        }
      }
    }
  }
}
```

`intellij.plugin` builds an IntelliJ plugin written in Java with the same options and properties as
the Kotlin JVM one.

### Kotlin

```
hubdle {
  kotlin {
  }
}
```

`kotlin` is the parent of the Kotlin features and it does not apply any Kotlin plugin.

#### Android

```
hubdle {
  kotlin {
    android {
      namespace "com.example"
      minSdk 23
      compileSdk 35
      library {
        main {
          dependencies {
            implementation ["org.example:implementation:1.0.0"]
          }
        }
        test {
          dependencies {
            implementation ["org.example:test:1.0.0"]
          }
        }
      }
    }
  }
}
```

`android` holds the Android options: `namespace` defaults to the project group and name, `minSdk`
to `23` and `compileSdk` to `35`. `library` applies the Android Library plugin, which compiles
Kotlin with its built-in Kotlin support. The sources of each source set are in `<name>/kotlin`,
`<name>/java`, `<name>/res`, `<name>/resources`, `<name>/assets` and `<name>/AndroidManifest.xml`,
for example `main/kotlin` or `test/kotlin`, and `main` and `test` add the dependencies of their
`dependencies` block to the `main` and `test` source sets, `test` also gets `kotlin-test-junit`.
With `publishing`, the `release` variant is published with its sources and javadoc jars.

```
hubdle {
  kotlin {
    android {
      application {
        applicationId "com.example.app"
        versionCode 1
        versionName "0.1.0"
        main {
        }
        test {
        }
      }
    }
  }
}
```

`application` applies the Android Application plugin with the same sources, dependencies and
features as `library`, `applicationId` defaults to the `namespace`, `versionCode` to `1` and
`versionName` to `0.1.0`. Applications are never published.

```
hubdle {
  kotlin {
    android {
      features {
        jvmVersion 21
        jvmToolchain {
          javaVersion 17
        }
        buildFeatures {
          aidl false
          buildConfig true
          compose false
          resValues false
          shaders false
          viewBinding false
        }
      }
    }
  }
}
```

`features` is enabled by default and sets the Java `compileOptions` to `jvmVersion` (`17` by
default), or the Kotlin JVM toolchain when `jvmToolchain` is enabled. `buildFeatures`, also enabled
by default, configures the Android build features: `aidl`, `buildConfig` and `resValues` default to
`true` in applications and `false` in libraries, and `compose`, `shaders` and `viewBinding` to
`false`.

The `config` features (`analysis`, `coverage`, `explicitApi`, `format`, `languageSettings`,
`testing`) and the `kotlin.features` apply to libraries and applications too, except `buildKonfig`,
which only supports the Kotlin JVM and Multiplatform plugins. The Android SDK is found with
`ANDROID_HOME` or the `sdk.dir` property in `local.properties`.

#### Compiler plugin and compiler library

```
settings {
  plugins [
    { id "com.javiersc.hubdle.declarative", version "..." },
    { id "org.jetbrains.kotlin.compiler.plugin.devkit", version "0.2.0" }
  ]
}
```

```
hubdle {
  kotlin {
    compilerPlugin {
      componentRegistrar "com.example.ExampleRegistrar"
      commandLineProcessor "com.example.ExampleCLP"
      classLoaderId "com.example.loader"
      pluginId "com.example"
      generatedClassesPackage "com.example.generated"
      cliVersions {
        min "2.4.0"
        max "2.5.0"
        betaAndRc :latest
      }
      ideaVersions {
        min "263"
        max 263
        includeRc false
        includeEap false
      }
      testAgainst ["2.4.10"]
      useLatestDev false
      useLatestBootstrap false
      defaultTestVersion "2.4.21"
      companionLibraries [":annotations"]
      generateTests true
      generateTestsClass "com.example.GenerateTestsKt"
      versionHierarchy {
        splitDev ["2.4.20"]
      }
      main {
      }
      test {
      }
    }
  }
}
```

`compilerPlugin` and `compilerLibrary` build a Kotlin compiler plugin, or a library for compiler
plugins, with the [Kotlin Compiler Plugin DevKit](https://github.com/Kotlin/compiler-plugin-dev-kit),
so the settings must apply its settings plugin. They apply the DevKit `compiler-plugin` or
`compiler-library` plugin, which applies the Kotlin Multiplatform plugin with one target per Kotlin
compiler version. `compilerLibrary` has the same options as `compilerPlugin`, except
`componentRegistrar`, `commandLineProcessor` and `classLoaderId`.

The DevKit source sets use the Hubdle layout: `commonMain` is `common/main`, `commonTestFixtures`
is `common/testFixtures`, `generateTests` is `common/generateTests`, `generateTestsCli` is
`cli/generateTests`, and the test data of a test source set lives in `data` instead of `resources`,
for example `common/test/data`. `versionHierarchy` groups the Kotlin versions in source sets:
`splitDev ["2.4.20"]` creates `pre2420Dev/main` and `post2420Dev/main`. The versions of `preDev`,
`postDev`, `splitDev` and `splitDevCli` are `major.minor.patch` Kotlin versions.

The `deleteCompilerTextTestFiles` task deletes the dumps of the compiler tests (`.txt` and `.patch`
files of the test data), except the ones with `TODO` or `DISABLED` in their path.

#### Compiler options

```
hubdle {
  kotlin {
    compilerOptions {
      apiVersion "2.2"
      languageVersion "2.3"
    }
  }
}
```

`compilerOptions` sets the Kotlin API and language versions of every Kotlin compilation task.
Each version is a Kotlin version such as `"2.3"`, and the Kotlin Gradle Plugin default is kept when
it is not written.

#### Features

```
hubdle {
  kotlin {
    features {
    }
  }
}
```

`features` is the parent of the Kotlin features shared by every Kotlin project, and it is enabled by
default in every `kotlin`. Each feature is applied once a Kotlin plugin is applied.

```
hubdle {
  kotlin {
    features {
      coroutines {
      }
    }
  }
}
```

`coroutines` adds `kotlinx-coroutines-core` to the `main` and `commonMain` source sets,
`kotlinx-coroutines-test` to the `test`, `commonTest`, `testFixtures`, `testIntegration` and
`testFunctional` source sets, and `kotlinx-coroutines-android` to the `main` and `androidMain`
source sets of the Android projects, with the version of the Hubdle catalog.

```
hubdle {
  kotlin {
    features {
      extendedStdlib {
      }
    }
  }
}
```

`extendedStdlib` adds the [extended stdlib](https://github.com/JavierSegoviaCordoba/kotlin-stdlib)
`kotlin-stdlib` to the main and test source sets, and `kotlin-test` with the artifact of the test
framework of the first test task (`kotlin-test-junit`, `kotlin-test-junit5` or
`kotlin-test-testng`) to the `test`, `testFixtures`, `testIntegration` and `testFunctional` source
sets, with the version of the Hubdle catalog. It is enabled by default in every `features`.

```
hubdle {
  kotlin {
    features {
      kotest {
      }
    }
  }
}
```

`kotest` adds the [Kotest](https://kotest.io) `kotest-assertions-core` to the `test`, `commonTest`,
`testFixtures`, `testIntegration` and `testFunctional` source sets, with the version of the Hubdle
catalog.

```
hubdle {
  kotlin {
    features {
      serialization {
        csv false
        flf false
        json true
      }
    }
  }
}
```

`serialization` applies the Kotlin serialization plugin and adds `kotlinx-serialization-core` to the
`main` and `commonMain` source sets, with `kotlinx-serialization-json` when `json` is `true`
(default), and the [softwork](https://github.com/hfhbd/kotlinx-serialization-csv) CSV and FLF formats
when `csv` and `flf` are `true` (both `false` by default), with the versions of the Hubdle catalog.

```
hubdle {
  kotlin {
    features {
      atomicfu {
        jsIrTransformation false
        jvmIrTransformation false
        nativeIrTransformation false
      }
    }
  }
}
```

`atomicfu` applies the Kotlin [atomicfu](https://github.com/Kotlin/kotlinx-atomicfu) compiler plugin
with the JS, JVM and native IR transformations, all `false` by default.

```
hubdle {
  kotlin {
    features {
      buildKonfig {
        packageName "com.example"
        objectName "BuildKonfig"
        fields [
          { name "greeting", value "Hello" },
          { type :int, name "answer", value "42" }
        ]
      }
    }
  }
}
```

`buildKonfig` applies the [BuildKonfig](https://github.com/yshrsmz/BuildKonfig) plugin with the
package name, the object name and the default config fields. Each field type is `:string`
(default), `:int`, `:long`, `:float` or `:boolean`.

```
hubdle {
  kotlin {
    features {
      compose {
      }
    }
  }
}
```

`compose` applies the [Compose Multiplatform](https://github.com/JetBrains/compose-multiplatform)
plugin and the Kotlin Compose compiler plugin, and adds `activity-compose`, with the version of the
Hubdle catalog, to the `main` source set of the Android projects.

```
hubdle {
  kotlin {
    features {
      kopy {
        functions [:copy, :invoke]
        visibility :auto
      }
    }
  }
}
```

`kopy` applies the [Kopy](https://github.com/JavierSegoviaCordoba/kopy) and the Kotlin atomicfu
plugins. `functions` are the generated copy functions, `:copy` and `:invoke` by default, and
`visibility` is the visibility of the generated functions: `:auto` (default), `:public`,
`:internal`, `:protected` or `:private`.

```
hubdle {
  kotlin {
    features {
      molecule {
      }
    }
  }
}
```

`molecule` applies the Kotlin Compose compiler plugin and adds the
[Molecule](https://github.com/cashapp/molecule) `molecule-runtime`, with the version of the Hubdle
catalog, to the `main` and `commonMain` source sets.

```
hubdle {
  kotlin {
    features {
      powerAssert {
        functions ["kotlin.assert", "kotlin.test.assertTrue"]
        includedSourceSets ["test"]
      }
    }
  }
}
```

`powerAssert` applies the Kotlin [Power-assert](https://kotlinlang.org/docs/power-assert.html)
compiler plugin, and it is enabled by default in every `features`. `functions` are the transformed
functions, by default the `kotlin`, `kotlin.test` and extended stdlib `kotlin-test` assertions, and
`includedSourceSets` are the transformed source sets, by default the ones whose name starts with
`test` or ends with `Test`.

```
hubdle {
  kotlin {
    features {
      sqlDelight {
        databases [
          {
            name "Database",
            packageName "com.example.db",
            dialect "app.cash.sqldelight:sqlite-3-38-dialect:2.4.1",
            srcDirs ["main/sqldelight"]
          }
        ]
      }
    }
  }
}
```

`sqlDelight` applies the [SQLDelight](https://github.com/sqldelight/sqldelight) plugin and registers
`databases`, each one with its name, package name, optional dialect and source directories, which
default to `main/sqldelight`.

#### Gradle plugin and Gradle library

```
hubdle {
  kotlin {
    gradlePlugin {
      extendedGradle true
      plugins [
        {
          name "example"
          id "com.example"
          implementationClass "com.example.ExamplePlugin"
          displayName "Example"
          description "Example plugin"
          tags ["example"]
        }
      ]
      features {
        jvmVersion 21
        jvmToolchain {
          javaVersion 17
        }
      }
      main {
      }
      test {
      }
      testFixtures {
      }
      testFunctional {
      }
      testIntegration {
      }
    }
  }
}
```

`gradlePlugin` builds a Gradle plugin written in Kotlin. It applies the Kotlin JVM plugin with the
same layout and source sets as `jvm`, and the `java-gradle-plugin`, `maven-publish` and
[Gradle TestKit](https://github.com/autonomousapps/dependency-analysis-gradle-plugin/tree/main/testkit)
plugins, declares the `plugins`, sets the website and the VCS URL to the `pom.url` and `pom.scm.url`
values, and validates the plugins with the stricter validation. `extendedGradle`, enabled by default,
adds the Gradle API, the Gradle Kotlin DSL and the `gradle-extensions` library to `main`, and the
Gradle TestKit and the `gradle-test-extensions` library to the test source sets.

The TestKit plugin publishes the plugin and its project dependencies to `build/functionalTestRepo`
before the `functionalTest` task runs. The functional tests live in `testFunctional/kotlin`, and
`testFunctional` configures their dependencies. The tests get the repository and the version from
the `com.autonomousapps.plugin-under-test.repo` and `com.autonomousapps.plugin-under-test.version`
system properties. With `publishing`, the plugin is published to Maven repositories and, with
`gradlePortal`, to the Gradle Plugin Portal.

```
hubdle {
  kotlin {
    gradleLibrary {
      features {
        jvmVersion 21
      }
      main {
      }
      test {
      }
      testFixtures {
      }
      testIntegration {
      }
    }
  }
}
```

`gradleLibrary` builds a Kotlin JVM library that a Gradle plugin depends on, and applies the Gradle
TestKit plugin, so it is published to the functional tests repository too.

`features` is enabled by default in both. `jvmVersion`, `17` by default, sets the Java source and
target compatibility and the Kotlin JVM target, and `jvmToolchain` sets the JVM toolchain instead,
like `jvm.features`. The `config` features and the `kotlin.features` apply to both.

```
hubdle {
  kotlin {
    gradlePlugin {
      compilerPluginDevKit {
        compilerPlugin ":example-compiler"
        cliVersions {
          min "2.4.0"
        }
        testAgainst ["2.4.10"]
        useLatestDev false
        useLatestBootstrap false
        defaultTestVersion "2.4.21"
        companionLibraries [":annotations"]
        pluginId "com.example"
        generatedClassesPackage "com.example.generated"
      }
    }
  }
}
```

`compilerPluginDevKit` builds the Gradle plugin of a Kotlin compiler plugin with the DevKit
`gradle-plugin` plugin, so the settings must apply the DevKit settings plugin. `compilerPlugin` is a
project path (`:example-compiler`), the artifact of a project with the same group and version
(`example-compiler`), or coordinates (`com.example:example-compiler:1.0.0`). The DevKit runs the
functional tests in `testFunctional/kotlin` against every Kotlin version, one `<version>FunctionalTest`
task each, and `allVersionedFunctionalTests` runs all of them.

#### JVM

```
hubdle {
  kotlin {
    jvm {
    }
  }
}
```

`jvm` applies the Kotlin JVM plugin and adds `kotlin-test` to the `test` source set. The sources of
each source set are in `<sourceSet>/kotlin`, `<sourceSet>/java` and `<sourceSet>/resources`, for
example `main/kotlin` and `test/resources`, and in the same directories inside `build/generated`.

```
hubdle {
  kotlin {
    jvm {
      main {
        dependencies {
          api [{ project ":library" }]
          implementation ["org.example:implementation:1.0.0"]
          compileOnly ["org.example:compile-only:1.0.0"]
          runtimeOnly ["org.example:runtime-only:1.0.0"]
        }
      }
      test {
        dependencies {
          implementation ["org.example:test:1.0.0"]
        }
      }
    }
  }
}
```

`main` and `test` add the dependencies of their `dependencies` block to the source set. Each
dependency is a module notation, `"group:name:version"`, or a project of the build,
`{ project ":path" }`.

```
hubdle {
  kotlin {
    jvm {
      testFixtures {
      }
    }
  }
}
```

`testFixtures` applies the Java test fixtures plugin, with its sources in `testFixtures/kotlin`,
`testFixtures/java` and `testFixtures/resources`. The fixtures see the internal declarations of
`main`, and `test` depends on them. It accepts a `dependencies` block like `main`.

```
hubdle {
  kotlin {
    jvm {
      testIntegration {
      }
      testFunctional {
      }
    }
  }
}
```

`testIntegration` and `testFunctional` add the `testIntegration` and `testFunctional` source sets,
with their sources in `<sourceSet>/kotlin`, `<sourceSet>/java` and `<sourceSet>/resources`, and the
`integrationTest` and `functionalTest` tasks, which run after `test` and are run by `tests` and
`check`. They see the internal declarations of `main` and, with `testFixtures`, the fixtures, and
they depend on `kotlin-test` for the framework of their task. They accept a `dependencies` block
like `main`.

```
hubdle {
  kotlin {
    jvm {
      features {
        jvmVersion 21
        jvmToolchain {
          javaVersion 21
          vendor :azul
          implementation :vendorSpecific
        }
      }
    }
  }
}
```

`features` is the parent of the Kotlin JVM features, and it is enabled by default in every `jvm`
project. `jvmVersion` sets the Java source and target
compatibility and the Kotlin JVM target, and it defaults to `17`. `jvmToolchain` sets the JVM
toolchain of Kotlin and Java instead of `jvmVersion`: `javaVersion` defaults to `17`, `vendor` is a
vendor name or one of `:adoptium`, `:amazon`, `:apple`, `:azul`, `:bellsoft`, `:graalVm`,
`:hewlettPackard`, `:ibm`, `:jetbrains`, `:microsoft`, `:oracle`, `:sap` and `:tencent`, and
`implementation` is `:vendorSpecific` or `:j9`.

```
hubdle {
  kotlin {
    jvm {
      features {
        application {
          mainClass "com.example.MainKt"
        }
      }
    }
  }
}
```

`application` applies the Gradle Application plugin, so the project can be run with the `run` task
and distributed with `installDist` and `distZip`, and `mainClass` is the class with the `main`
function.

```
hubdle {
  kotlin {
    jvm {
      features {
        intellij {
          plugin {
            sinceBuild "253"
            version "2025.3"
          }
        }
      }
    }
  }
}
```

`intellij` is the parent of the IntelliJ features. `plugin` applies the
[IntelliJ Platform Gradle Plugin](https://github.com/JetBrains/intellij-platform-gradle-plugin),
adds Maven Central and the IntelliJ Platform repositories, depends on IntelliJ IDEA `version` and
the platform test framework, and makes `check` depend on `verifyPlugin`. The plugin name is the
`pom.name` property, its version is the project version, and its change notes are the HTML of the
current version generated by the `changelog` feature of the root project. Each value defaults to a
property:

| Value                                  | Property                                 |
|----------------------------------------|------------------------------------------|
| `sinceBuild`                           | `intellij.sinceBuild`                    |
| `version`                              | `intellij.version`                       |
| `token`                                | `intellij.token`                         |
| `jetbrainsMarketplaceCertificateChain` | `jetbrains.marketplace.certificateChain` |
| `jetbrainsMarketplaceKey`              | `jetbrains.marketplace.key`              |
| `jetbrainsMarketplaceKeyPassphrase`    | `jetbrains.marketplace.keyPassphrase`    |

`token` is used by `publishPlugin`, and the JetBrains Marketplace values by `signPlugin`.

#### Multiplatform

```
hubdle {
  kotlin {
    multiplatform {
    }
  }
}
```

`multiplatform` applies the Kotlin Multiplatform plugin with the default hierarchy template and adds
`kotlin-test` and `kotlin-test-annotations-common` to the `commonTest` source set. The sources of
each source set are in `<target>/<compilation>/kotlin` and `<target>/<compilation>/resources`, for
example `common/main/kotlin` for `commonMain` and `jvm/test/resources` for `jvmTest`, and in the same
directories inside `build/generated`.

```
hubdle {
  kotlin {
    multiplatform {
      common {
        main {
          dependencies {
            implementation ["org.example:implementation:1.0.0"]
          }
        }
        test {
          dependencies {
            implementation ["org.example:test:1.0.0"]
          }
        }
      }
    }
  }
}
```

`common` is enabled by default in every `multiplatform` project, and its `main` and `test` add the
dependencies of their `dependencies` block to the `commonMain` and `commonTest` source sets.

```
hubdle {
  kotlin {
    multiplatform {
      jvm {
        main {
          dependencies {
            implementation ["org.example:implementation:1.0.0"]
          }
        }
        test {
          dependencies {
            implementation ["org.example:test:1.0.0"]
          }
        }
      }
    }
  }
}
```

`jvm` adds the JVM target, with its sources in `jvm/main` and `jvm/test`, and its `main` and `test`
add the dependencies of their `dependencies` block to the `jvmMain` and `jvmTest` source sets.

```
hubdle {
  kotlin {
    multiplatform {
      android {
        namespace "com.example"
        minSdk 23
        compileSdk 35
        main {
          dependencies {
            implementation ["org.example:implementation:1.0.0"]
          }
        }
        test {
          dependencies {
            implementation ["org.example:test:1.0.0"]
          }
        }
      }
      jvmAndAndroid {
      }
    }
  }
}
```

`android` applies the Android Kotlin Multiplatform Library plugin and adds the Android target with
host tests, with its sources in `android/main` and `android/test`. `namespace` defaults to the
project group and name, `minSdk` to `23` and `compileSdk` to `35`, and `main` and `test` add the
dependencies of their `dependencies` block to the `androidMain` and `androidHostTest` source sets,
which also gets `kotlin-test-junit`. The Android SDK is found with `ANDROID_HOME` or the `sdk.dir`
property in `local.properties`.

`jvmAndAndroid` adds the `jvmAndAndroid/main` and `jvmAndAndroid/test` sources to the JVM and
Android source sets.

```
hubdle {
  kotlin {
    multiplatform {
      js {
        browser true
        nodejs true
        main {
          dependencies {
            implementation ["org.example:implementation:1.0.0"]
          }
        }
      }
    }
  }
}
```

`js` adds the JS target, with its sources in `js/main` and `js/test`. `browser` and `nodejs`, both
`false` by default, add the browser and Node.js environments with their `jsBrowserTest` and
`jsNodeTest` tasks, and `main` and `test` add the dependencies of their `dependencies` block to the
`jsMain` and `jsTest` source sets.

```
hubdle {
  kotlin {
    multiplatform {
      wasm {
        main {
          dependencies {
            implementation ["org.example:implementation:1.0.0"]
          }
        }
        js {
          browser true
          d8 true
          nodejs true
        }
        wasi {
          wasmtime true
        }
      }
    }
  }
}
```

`wasm` is the parent of the Wasm targets, and its `main` and `test` add the dependencies of their
`dependencies` block to the `main` and `test` source sets of every Wasm target. `js` adds the Wasm
JS target, with its sources in `wasmJs/main` and `wasmJs/test`, and `browser`, `d8` and `nodejs` add
its environments. `wasi` adds the Wasm WASI target, with its sources in `wasmWasi/main` and
`wasmWasi/test`, and `wasmtime` adds its Wasmtime environment. The environments are `false` by
default, and `js` and `wasi` accept `main` and `test` like `wasm`.

```
hubdle {
  kotlin {
    multiplatform {
      apple {
        allEnabled false
        main {
          dependencies {
            implementation ["org.example:implementation:1.0.0"]
          }
        }
        ios {
          allEnabled false
          iosArm64 {
            main {
              dependencies {
                implementation ["org.example:ios-arm64:1.0.0"]
              }
            }
          }
          iosSimulatorArm64 {
          }
          iosX64 {
          }
        }
        macos {
          macosArm64 {
          }
        }
        tvos {
          tvosArm64 {
          }
          tvosSimulatorArm64 {
          }
        }
        watchos {
          watchosArm64 {
          }
          watchosDeviceArm64 {
          }
          watchosSimulatorArm64 {
          }
        }
      }
    }
  }
}
```

`apple` is the parent of the Apple targets, grouped in `ios`, `macos`, `tvos` and `watchos`. Each
target block adds that target, `allEnabled` adds every target of the group, or of every group in
`apple`, and a target block with `enabled false` is not added. `apple`, the groups and the targets
accept `main` and `test` blocks that add the dependencies of their `dependencies` block to their
source sets, for example `appleMain`, `iosTest` or `iosArm64Main`, with the sources in
`<name>/main` and `<name>/test`.

```
hubdle {
  kotlin {
    multiplatform {
      native {
        allEnabled false
      }
      linux {
        linuxArm64 {
        }
        linuxX64 {
        }
      }
      mingw {
        mingwX64 {
        }
      }
    }
  }
}
```

`linux` and `mingw` work like the `apple` groups: each target block adds that target, `allEnabled`
adds every target of the group, and the groups and targets accept `main` and `test`. `native` accepts
`main` and `test` for the `nativeMain` and `nativeTest` source sets, and its `allEnabled` adds every
Apple, Linux and MinGW target. The Android Native targets are not supported because they are
deprecated in Kotlin 2.5.

```
hubdle {
  kotlin {
    multiplatform {
      minimumTargetPerOs true
      native {
        allEnabled true
      }
    }
  }
}
```

`minimumTargetPerOs`, `false` by default, only adds the native targets that are built on the current
operating system: the Apple targets on macOS, the Linux targets on Linux and the MinGW targets on
Windows.
