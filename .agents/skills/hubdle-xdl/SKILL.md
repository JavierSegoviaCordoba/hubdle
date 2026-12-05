---
name: hubdle-xdl
description: Add or change Hubdle Declarative features built with Gradle's XDL (the second iteration of Declarative Gradle). Use when touching hubdle-declarative, hubdle-declarative-features or platform, writing .xdls schemas, .xdl plugin descriptors, reactions, or their integration tests.
---

# Hubdle XDL

## Shape

- `platform` owns the `HubdleFeature` trait (`enabled`, `loggingEnabled`), the `Enabled` union,
  the `hubdle {}` root, the property sources, the enabled and logging helpers, and the XDL test
  fixtures (`xdlNode`, `featureNode`, `xdlBranchNode`, `reactionScope`, `XdlGradleTestKitTest`).
- Each `hubdle-declarative-features/*` module owns one feature: an `extension` for its parent, a
  reaction and its enabled helpers. A feature module depends on its parent module.
- `hubdle-declarative` owns the root reaction and the plugin descriptor
  `main/xdl/com.javiersc.hubdle.declarative.xdl`, which lists every reaction and the plugin
  metadata. `xdl-gradle-plugin` registers the plugin from it, with the generated carrier as the
  plugin class.

## New feature

1. Create the module with the same build file as a sibling feature, depending on its parent
   module.
2. Add the schema in `main/xdl/<block>.xdls`:

   ```
   package hubdle.declarative.<feature>.dsl

   import hubdle.platform.dsl
   import hubdle.declarative.<parent>.dsl

   extension Hubdle<Feature> with HubdleFeature for Hubdle<Parent> {
     <block> {
       someOption: String = "default"
     }
   }
   ```

3. Add `isHubdle<Feature>Enabled.kt` with `Hubdle<Feature>.isEffectivelyEnabled(project, scope)`
   and `ReactionScope.isHubdle<Feature>Enabled(project)`, built on `isFeatureEnabled` and the
   parent's helper.
4. Add `internal class Hubdle<Feature>Reaction : Reaction<Hubdle<Feature>, Project>` with `NAME`
   and `PATH` (the full block path, such as `"hubdle.config.analysis"`) constants, doing nothing
   unless `data.isEffectivelyEnabled(project, scope)`. Only `ReactionScope.isHubdle<Feature>Enabled`
   is public, and only when the feature has children.
5. Add the reaction to the plugin descriptor and the module to `hubdle-declarative` dependencies.
6. Add functional tests extending `XdlGradleTestKitTest`, with `basic` and `hubdle-disabled`
   sandboxes, like the sibling features.
7. Add integration tests calling the reaction with facades built by
   `Facade.from(featureNode(...), providers)` and `reactionScope(parent, ..., hubdle)`, nearest
   ancestor first. `featureNode` only adds the trait defaults, so pass every other field with a
   default.

## Rules

- A reaction only runs when its block is written, so a feature without a block is not applied,
  and a written block is enabled unless `enabled` says otherwise.
- Avoid nullable fields: give every field a literal default (`Bool = true`, `String = ""`).
  Keep `?` only when the default is computed at build time; defaults can't reference other
  fields.
- `enabled` resolves in this order: the `hubdle.<path>.enabled` property, the `Enabled` value,
  the parent. Read Gradle properties and environment variables with `findGradleProperty`,
  `findEnvironmentVariable` and `findPropertyOrEnvironmentVariable`, never with `providers`
  directly, so `local.properties`, `.env` and every name variant work.
- Ancestors are in the `ReactionScope`; the feature data itself is not.
- Read DSL values with `get()`/`orNull` in reactions: the data is complete when they run.
- Keep `gradleApi()` `compileOnly` in `platform`: on the plugin classpath it breaks the facades.

## Build wiring

- `xdl()` from `buildSrc` applies `xdl-gradle-plugin`, reads schemas from `main/xdl` and writes
  into `build/generated/main`.
- Each module adds `kotlin.srcDir(layout.buildDirectory.dir("generated/main/java"))` to `main`,
  since Hubdle resets the Kotlin source directories.
- Don't declare the plugin in `gradlePlugin`: the descriptor already registers it.

## Testing

- Integration tests cover the reactions with ProjectBuilder.
- Functional tests run `.xdl` builds with TestKit through `XdlGradleTestKitTest`. XDL only loads
  schemas from the settings classpath, so it adds the plugin classpath to it with an init script.
  Use `xdlGradlew` instead of `gradlew`.
