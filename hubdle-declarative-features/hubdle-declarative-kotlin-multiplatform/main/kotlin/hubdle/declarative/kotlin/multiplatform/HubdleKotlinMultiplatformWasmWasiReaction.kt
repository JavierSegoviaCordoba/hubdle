package hubdle.declarative.kotlin.multiplatform

import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformWasmWasi
import hubdle.platform.configureDependencies
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet
import org.jetbrains.kotlin.gradle.targets.js.dsl.KotlinWasmWasiTargetDsl

@OptIn(ExperimentalWasmDsl::class)
internal class HubdleKotlinMultiplatformWasmWasiReaction :
    Reaction<HubdleKotlinMultiplatformWasmWasi, Project> {

    override fun on(
        data: HubdleKotlinMultiplatformWasmWasi,
        project: Project,
        scope: ReactionScope,
    ) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.pluginManager.withPlugin(KOTLIN_MULTIPLATFORM_PLUGIN_ID) { _: AppliedPlugin ->
                val kotlin: KotlinMultiplatformExtension =
                    project.extensions.getByType(KotlinMultiplatformExtension::class.java)
                val wasmWasi: KotlinWasmWasiTargetDsl = kotlin.wasmWasi()
                if (data.wasmtime().get()) wasmWasi.wasmtime()
                kotlin.sourceSets.named(WASM_WASI_MAIN).configure { sourceSet: KotlinSourceSet ->
                    sourceSet.configureDependencies(data.main())
                }
                kotlin.sourceSets.named(WASM_WASI_TEST).configure { sourceSet: KotlinSourceSet ->
                    sourceSet.configureDependencies(data.test())
                }
            }
        }
    }

    companion object {
        const val NAME: String = "wasi"
        const val PATH: String = "hubdle.kotlin.multiplatform.wasm.wasi"
        private const val KOTLIN_MULTIPLATFORM_PLUGIN_ID: String =
            "org.jetbrains.kotlin.multiplatform"
        private const val WASM_WASI_MAIN: String = "wasmWasiMain"
        private const val WASM_WASI_TEST: String = "wasmWasiTest"
    }
}
