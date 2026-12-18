# Coverage

Get the aggregated code coverage of all projects with the Kover settings plugin
(`org.jetbrains.kotlinx.kover.aggregation`), which is compatible with the Gradle Isolated Projects.

## Overview

- hubdleSettings
    - coverage
        - `isEnabled: Property<Boolean>` // false
        - `enabled(value: Boolean = true)`
        - `kover(action: Action<KoverSettingsExtension>)`

## Configuration

Calling `coverage()` enables the coverage of all projects, so the `-Pkover` Gradle property is not
needed. The `tests` task of the root project depends on the `koverHtmlReport` and `koverXmlReport`
tasks, which generate the aggregated reports in:

- `build/reports/kover/html`
- `build/reports/kover/report.xml`

The test compilations, `test` and the ones ending with `Test`, like
`integrationTest` and `functionalTest`, are not included in the reports. Use the Kover settings
extension to exclude other classes.

Kover 0.9.11 still includes the test fixtures (`testFixtures`), which the next Kover release
excludes ([kotlinx-kover#841](https://github.com/Kotlin/kotlinx-kover/pull/841)), and the
`generateTests` compilations of the Kotlin Compiler Plugin DevKit, which Kover can't exclude yet
([kotlinx-kover#846](https://github.com/Kotlin/kotlinx-kover/issues/846)). Sonar analyses both as
tests.

```kotlin
hubdleSettings {
    coverage()
}
```

```kotlin
hubdleSettings {
    coverage {
        kover {
            reports {
                excludedClasses.add("com.example.functional.*")
            }
        }
    }
}
```

Sonar imports the XML report with `sonar.coverage.jacoco.aggregateXmlReportPaths` in the root
project.

The JaCoCo engine is not available in the Kover settings plugin, and the
`org.jetbrains.kotlinx.kover` plugin can't be applied to a project if the coverage is enabled.
