@file:Suppress("PackageDirectoryMismatch")

// Every Hubdle feature is enabled in this sandbox, in the root project and in its subprojects, so
// the `AllFeaturesTest` functional test checks that they work together with the configuration
// cache and Isolated Projects. Add every new feature here.
//
// TODO: add `roborazzi()` and `penpot()` once they are merged.
//
// TODO: add `kotlin { android { application() } }` and `kotlin { android { library() } }` once
//  Hubdle supports AGP's built-in Kotlin. They fail even without Isolated Projects: Hubdle applies
//  the Kotlin Android plugin, which AGP 9 rejects unless `android.builtInKotlin=false`, and uses the
//  Kotlin source sets of Android projects, an error in Kotlin 2.5
//  (https://kotl.in/gradle/agp-built-in-kotlin, https://youtrack.jetbrains.com/issue/KT-74451).
//  Meanwhile, the Android target of the `multiplatform` project covers Android.
//
// TODO: add `kotlin { compilerLibrary() }`, `kotlin { compilerPlugin() }` and
//  `gradle { plugin { compilerPluginDevKit() } }` once the Kotlin Compiler Plugin DevKit supports
//  Isolated Projects. DevKit 0.2.0 applies the Kotlin Wasm `D8Plugin` (`applyNeededPlugins` in
//  `DevKitCompilerPlugin.kt`), which accesses the plugins of the root project from each project.
//  `KotlinCompilerLibraryTest` and `KotlinCompilerPluginTest` cover them without Isolated Projects.
//
// TODO: add `intellij { plugin() }` once it can be built in a reasonable time: it downloads an
//  IntelliJ IDEA distribution, over 1 GB, and `check` runs the IntelliJ Plugin Verifier, which
//  downloads the IDEs to verify against.

plugins { //
    id("com.javiersc.hubdle")
}

hubdleSettings {
    autoInclude()
    buildScan { //
        publishAlways.set(false)
    }
    catalog()
    coverage()
}
