# checkConventions

Checks the Hubdle conventions that stop working without any error after updating Hubdle, for
example, the sources of a directory that is not in any source set, which are not compiled or tested.

## Configuration

The task is registered only if the `hubdle.check.conventions` Gradle property is `true`, and then
the `check` and `tests` tasks depend on it.

```properties
hubdle.check.conventions=true
```

## Checks

### Source directories

Every `kotlin` or `java` directory with files in a source set directory, as `main/kotlin`, or in a
Kotlin Multiplatform source set directory, as `jvm/main/kotlin`, must be in a source set. The build
directory, the hidden directories and the directories of other projects or builds are skipped.

For example, after `testFunctional` and `testIntegration` were renamed to `functionalTest` and
`integrationTest`, the tests in the old directories would not run anymore:

```
These directories are not in any source set, so their sources are not compiled:
  - testFunctional/kotlin (the `testFunctional` source set is `functionalTest` now)
Move them to the directory of a source set, or add them to one.
```
