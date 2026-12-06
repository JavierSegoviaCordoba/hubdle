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
}
```

A written block is enabled unless `enabled false` is set. `loggingEnabled true`, or the
`hubdle.logging.enabled` Gradle property, logs what each feature does.
