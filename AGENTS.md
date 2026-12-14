# Hubdle

Guidance for coding agents working on this repository.

## Tests

Choose the cheapest kind of test that can catch the bug, in this order:

1. **Unit tests** (`hubdle-gradle-plugin/test`): pure logic, such as parsing, code generation or
   version calculations.
2. **Integration tests** (`hubdle-gradle-plugin/integrationTest`): how Hubdle wires a project.
   They use `GradleProjectTest` (Gradle `ProjectBuilder`) and run in milliseconds to seconds:

   ```kotlin
   internal class FixChecksTest : GradleProjectTest() {

       @Test
       fun `fix checks yarn 1`() {
           gradleProjectTest(name = "sandbox-project") {
               pluginManager.apply("com.javiersc.hubdle")
               hubdle { hubdle -> /* the DSL under test */ }
               project.evaluate()

               val fixChecks: Task = tasks.named("fixChecks").get()
               fixChecks.taskDependencies.getDependencies(fixChecks).map(Task::getName)
                   .shouldContain("updateKotlinAbi")
           }
       }
   }
   ```

   Use them for applied plugins, registered tasks, task dependencies (`check`, `fixChecks`...),
   extension values, source sets and dependencies. More examples:
   `integrationTest/.../gradle/GradleTestKitFeatureTest.kt` and
   `integrationTest/.../kotlin/multiplatform/KotlinMultiplatformPublishingTest.kt`.
3. **Functional tests** (`hubdle-gradle-plugin/functionalTest`, Gradle TestKit): only when the
   behaviour needs a real Gradle build and nothing cheaper can test it. Functional tests are much
   slower: each one starts a Gradle build of a sandbox project. Valid reasons:
   - a feature of the Hubdle **settings** plugin (`hubdleSettings { }`), which `ProjectBuilder`
     can't apply;
   - configuration cache or Isolated Projects compatibility of Hubdle's own code, which only
     `AllFeaturesTest` checks (see below);
   - a task implemented by Hubdle whose behaviour is only visible when it runs (for example a task
     that downloads and generates code).

   At most **one** functional test per feature, covering the main path; cover variants and options
   with integration or unit tests.

   **One functional test has every feature enabled**: `AllFeaturesTest` runs `build --dry-run`
   twice on the `all-features` sandbox (`functionalTest/resources/all-features`), a multi-project
   build that applies the settings plugin and enables every Hubdle feature, in the root project and
   in its subprojects, with the configuration cache and Isolated Projects. `--dry-run` configures
   every project and stores the configuration cache without downloading toolchains or compiling, so
   the test stays fast; don't make it run real tasks for every project. **Every new feature must be
   enabled in it**, in the root project or in a subproject:

   ```kotlin
   // all-features/library/build.gradle.kts
   hubdle {
       kotlin {
           jvm {
               features {
                   coroutines()
                   newFeature() // the new feature
               }
           }
       }
   }
   ```

   If a third-party plugin doesn't support Isolated Projects, disable only that part in the
   sandbox, with a comment that explains why and links the issue; never drop a feature silently.
   Add it to the list in [#1643](https://github.com/JavierSegoviaCordoba/hubdle/issues/1643).

   `intellij { plugin() }` has no tests: a functional test needs IntelliJ IDEA, over 1 GB to
   download, which costs too much CI time, and an integration test can't apply the IntelliJ
   Platform plugin, which reads the build settings that `ProjectBuilder` doesn't have ("The
   settings are not yet available for build ':'").

**Don't test third-party plugins.** Compose, Roborazzi, Detekt, Kover, Spotless, Dokka, the Kotlin
ABI validation, Molecule, Power-assert and the rest have their own tests in their repositories.
Hubdle's tests check only that Hubdle applies and configures them (an integration test), never
that those plugins work (for example, no test that records a Roborazzi screenshot or runs Detekt to
read its report).

**Tests never publish anything**: no Build Scans (pass `--no-scan` to Gradle TestKit builds) and no
remote repositories.
