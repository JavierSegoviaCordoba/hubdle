---
name: hubdle-xdl
description: Add or change Hubdle Declarative features built with Gradle's XDL (the second iteration of Declarative Gradle). Use when touching hubdle-declarative, hubdle-declarative-features or platform, writing .xdls schemas, .xdl plugin descriptors, reactions, or their integration tests.
---

# Hubdle XDL

## Shape

- `platform` owns the `HubdleFeature` trait (`enabled`, `loggingEnabled`), the `hubdle {}` root,
  the enabled and logging helpers, and the XDL test fixtures (`xdlNode`, `reactionScope`).
- Each `hubdle-declarative-features/*` module owns one feature: an `extension` for its parent, a
  reaction and its enabled helpers. A feature module depends on its parent module.
- `hubdle-declarative` owns the root reaction and the plugin descriptor
  `main/xdl/com.javiersc.hubdle.declarative.xdl`, which lists every reaction. The generated
  carrier, `xdl.generated.plugins.ComJavierscHubdleDeclarativePlugin`, is the plugin class.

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
       someOption: String?
     }
   }
   ```

3. Add `isHubdle<Feature>Enabled.kt` with `Hubdle<Feature>?.isEffectivelyEnabled(scope)` and
   `ReactionScope.isHubdle<Feature>Enabled`, built on the parent's helper and the feature default.
4. Add `Hubdle<Feature>Reaction : Reaction<Hubdle<Feature>, Project>`, public, with a `NAME`
   constant, doing nothing unless `data.isEffectivelyEnabled(scope)`.
5. Add the reaction to the plugin descriptor and the module to `hubdle-declarative` dependencies.
6. Add integration tests calling the reaction with facades built by
   `Facade.from(xdlNode(...), providers)` and `reactionScope(parent, ..., hubdle)`, nearest
   ancestor first.

## Rules

- A reaction only runs when its block is written, so a feature without a block is not applied.
- Ancestors are in the `ReactionScope`; the feature data itself is not.
- Read DSL values with `get()`/`orNull` in reactions: the data is complete when they run.
- Keep `gradleApi()` `compileOnly` in `platform`: on the plugin classpath it breaks the facades.

## Build wiring

- `xdl()` from `buildSrc` applies `xdl-gradle-plugin`, reads schemas from `main/xdl` and writes
  into `build/generated/main`.
- Each module adds `kotlin.srcDir(layout.buildDirectory.dir("generated/main/java"))` to `main`,
  since Hubdle resets the Kotlin source directories.
- The plugin is registered in `gradlePlugin`, because `xdl-gradle-plugin` only reads descriptors
  from `src/main/xdl`.
- `testFunctional()` stays enabled because Hubdle only registers `integrationTest` with it.

## Testing

- Integration tests cover the reactions with ProjectBuilder.
- TestKit can't load XDL schemas from the injected plugin classpath. To check `.xdl` scripts end
  to end, use a build whose `settings.gradle.xdl` has
  `pluginManagement { includedBuilds ["<repo>"] }` and the plugin repositories.
