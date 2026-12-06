# Binary compatibility validator

Check if there are any binary compatibility issues with the Kotlin Gradle plugin ABI validation.

## Overview

- binaryCompatibilityValidator
    - `isEnabled: Property<Boolean>` // false
    - `enabled(value: Boolean = true)`
    - `abiValidation(action: Action<AbiValidationExtension>)` // `@ExperimentalAbiValidation`

## Configuration

It must be applied in each Kotlin project which ABI has to be validated. The reference dumps are
stored in the `api` directory of each project.

```kotlin
hubdle {
    config {
       binaryCompatibilityValidator() 
    }
}
```

The ABI validation can be configured with the `abiValidation` function, which requires opting in to
`ExperimentalAbiValidation`.

```kotlin
@file:OptIn(ExperimentalAbiValidation::class)

import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation

hubdle {
    config {
        binaryCompatibilityValidator {
            abiValidation {
                filters {
                    exclude {
                        annotatedWith.add("com.example.InternalApi")
                    }
                }
            }
        }
    }
}
```

## Tasks

`checkKotlinAbi` is executed as part of the `check` task.

```shell
./gradlew checkKotlinAbi
```

`updateKotlinAbi` is executed as part of the `fixChecks` task.

```shell
./gradlew updateKotlinAbi
```
