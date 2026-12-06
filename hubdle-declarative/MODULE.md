# Module hubdle-declarative-gradle

# Hubdle Declarative

Hubdle conventions written with Gradle XDL. Every feature is disabled until its block is written.

## Usage

```
// settings.gradle.xdl
settings {
  plugins [
    { id "com.javiersc.hubdle.declarative", version "$version" }
  ]
}
```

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
      ignoreFailures false
      includes ["**/*.kt"]
      excludes ["**/generated/**"]
    }
  }
}
```

`analysis` applies [detekt](https://detekt.dev) on top of its default config, with the Hubdle
config that allows underscores in package names. Its sources are the Kotlin source directories,
without the build directory, once a Kotlin plugin is applied. `ignoreFailures` defaults to `true`,
`includes` replaces the default `**/*.kt` and `**/*.kts` patterns, and `excludes` adds patterns to
`**/build/**`.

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

### Kotlin

```
hubdle {
  kotlin {
  }
}
```

`kotlin` is the parent of the Kotlin features and it does not apply any Kotlin plugin.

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
