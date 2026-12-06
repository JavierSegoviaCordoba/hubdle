package hubdle.declarative.kotlin.multiplatform

import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformWasm
import hubdle.platform.configureDependencies
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal class HubdleKotlinMultiplatformWasmReaction :
    Reaction<HubdleKotlinMultiplatformWasm, Project> {

    override fun on(data: HubdleKotlinMultiplatformWasm, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.pluginManager.withPlugin(KOTLIN_MULTIPLATFORM_PLUGIN_ID) { _: AppliedPlugin ->
                val kotlin: KotlinMultiplatformExtension =
                    project.extensions.getByType(KotlinMultiplatformExtension::class.java)
                kotlin.sourceSets
                    .matching { sourceSet: KotlinSourceSet ->
                        sourceSet.name in WASM_MAIN_SOURCE_SETS
                    }
                    .configureEach { sourceSet: KotlinSourceSet ->
                        sourceSet.configureDependencies(data.main())
                    }
                kotlin.sourceSets
                    .matching { sourceSet: KotlinSourceSet ->
                        sourceSet.name in WASM_TEST_SOURCE_SETS
                    }
                    .configureEach { sourceSet: KotlinSourceSet ->
                        sourceSet.configureDependencies(data.test())
                    }
            }
        }
    }

    companion object {
        const val NAME: String = "wasm"
        const val PATH: String = "hubdle.kotlin.multiplatform.wasm"
        private const val KOTLIN_MULTIPLATFORM_PLUGIN_ID: String =
            "org.jetbrains.kotlin.multiplatform"
        private val WASM_MAIN_SOURCE_SETS: Set<String> = setOf("wasmJsMain", "wasmWasiMain")
        private val WASM_TEST_SOURCE_SETS: Set<String> = setOf("wasmJsTest", "wasmWasiTest")
    }
}
