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
      enabled true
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
}
```
