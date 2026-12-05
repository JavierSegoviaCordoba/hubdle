# Module hubdle-declarative-gradle

# Hubdle Declarative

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
  config {
    group "com.example"
    analysis {
      enabled GradleProperty { value "analysis.enabled" }
      sonar {
        projectKey "com.example:example"
      }
    }
    documentation {
      readme {
        badges {
          coverage false
        }
      }
    }
  }
  kotlin {
    enabled PropertyOrEnvironmentVariable { property "kotlin.enabled" }
  }
}
```

A feature is applied when its block is written. `enabled` accepts:

- `true` or `false`
- `GradleProperty { value "name", enabled false }`
- `EnvironmentVariable { value "NAME", enabled false }`
- `PropertyOrEnvironmentVariable { property "name", variable "NAME", enabled false }`, where
  `variable` defaults to `property`

The inner `enabled` is used when the property or the variable is not found.

The `hubdle.<path>.enabled` property, for example `hubdle.config.analysis.enabled`, overrides the
value written in the `.xdl`. Logging is enabled with `loggingEnabled` or overridden with the
`hubdle.logging.enabled` property.

### Sources

Gradle properties are read from, in this order:

1. The command line (`-P`)
2. `ORG_GRADLE_PROJECT_` environment variables
3. `local.properties`
4. `~/.gradle/gradle.properties`
5. `gradle.properties`

Environment variables are read from the environment and then from the `.env` file.
`PropertyOrEnvironmentVariable` reads the command line, the environment, `local.properties`,
`.env`, `~/.gradle/gradle.properties` and `gradle.properties`, in this order.

`foo.bar.baz`, `FOO.BAR.BAZ`, `foo_bar_baz` and `FOO_BAR_BAZ` are the same name in every source,
and camel case words are separated by underscores in uppercase names (`mavenCentral` is
`MAVEN_CENTRAL`).
