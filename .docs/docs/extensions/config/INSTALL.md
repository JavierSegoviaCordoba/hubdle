# Install

Any pre-commit can be installed easily by running:

## Overview

- install
    - `isEnabled: Property<Boolean>` // false
    - `enabled(value: Boolean = true)`
    - preCommits
        - `isEnabled: Property<Boolean>` // false
        - `enabled(value: Boolean = true)`
        - `tests: Property<Boolean>` // false
        - `applyFormat: Property<Boolean>` // false
        - `assemble: Property<Boolean>` // false
        - `checkAnalysis: Property<Boolean>` // false
        - `checkFormat: Property<Boolean>` // false
        - `checkKotlinAbi: Property<Boolean>` // false
        - `updateKotlinAbi: Property<Boolean>` // false

## Configuration

### Basic config

```kotlin
hubdle {
    config {
        install {
            preCommits()
        }
    }
}
```

### Advanced config

```kotlin
hubdle {
    config {
        install {
            preCommits {
                isEnabled.set(true)
                tests.set(true)
                applyFormat.set(true)
                assemble.set(true)
                checkAnalysis.set(true)
                checkFormat.set(true)
                checkKotlinAbi.set(true)
                updateKotlinAbi.set(true)
            }
        }
    }
}
```

## Tasks

```shell
./gradlew installTestsPreCommit
```

```shell
./gradlew installApplyFormatPreCommit
```

```shell
./gradlew installAssemblePreCommit
```

```shell
./gradlew installCheckAnalysisPreCommit
```

```shell
./gradlew installCheckFormatPreCommit
```

```shell
./gradlew installCheckKotlinAbiPreCommit
```

```shell
./gradlew installUpdateKotlinAbiPreCommit
```
