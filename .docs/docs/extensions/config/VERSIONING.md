# Versioning

Enable semantic versioning, or calendar versioning, for the current project.

More info [here](https://github.com/JavierSegoviaCordoba/semver-gradle-plugin)

## Overview

- versioning
    - semver
        - `isEnabled: Property<Boolean>` // true, it is not applied if `calver` is enabled
        - `enabled(value: Boolean = true)`
        - `tagPrefix: Property<String>` // `""` (empty string)
        - `mapVersion(action: VersionMapper)`
        - `semver(action: Action<SemverExtension>)`
    - calver
        - `isEnabled: Property<Boolean>` // false
        - `enabled(value: Boolean = true)`
        - `tagPrefix: Property<String>` // `""` (empty string)
        - `mapVersion(action: VersionMapper)`
        - `calver(action: Action<CalverExtension>)`

## Configuration

### Basic config

```kotlin
hubdle {
    config {
        versioning()
    }
}
```

### Advanced config

```kotlin
hubdle {
    config {
        versioning {
            semver {
                tagPrefix.set("v")
            }
        }
    }
}
```

### Calendar versioning

The version is `<year>.<month>.<micro>`, for example `2026.12.0`, with the year and the month of
the HEAD commit. Semver is not applied when calver is enabled.

```kotlin
hubdle {
    config {
        versioning {
            calver {
                tagPrefix.set("v")
            }
        }
    }
}
```

The `calver.tagPrefix` property works as `semver.tagPrefix`: only the projects with that tag prefix
are published, and it is the version prefix of the changelog.
