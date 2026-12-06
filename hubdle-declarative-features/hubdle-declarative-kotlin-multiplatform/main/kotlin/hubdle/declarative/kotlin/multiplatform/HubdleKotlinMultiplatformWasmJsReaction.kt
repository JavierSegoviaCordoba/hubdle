package hubdle.declarative.kotlin.multiplatform

import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformWasmJs
import hubdle.platform.configureDependencies
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet
import org.jetbrains.kotlin.gradle.targets.js.dsl.KotlinWasmJsTargetDsl

internal class HubdleKotlinMultiplatformWasmJsReaction :
    Reaction<HubdleKotlinMultiplatformWasmJs, Project> {

    override fun on(data: HubdleKotlinMultiplatformWasmJs, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.pluginManager.withPlugin(KOTLIN_MULTIPLATFORM_PLUGIN_ID) { _: AppliedPlugin ->
                val kotlin: KotlinMultiplatformExtension =
                    project.extensions.getByType(KotlinMultiplatformExtension::class.java)
                val wasmJs: KotlinWasmJsTargetDsl = kotlin.wasmJs()
                if (data.browser().get()) wasmJs.browser()
                if (data.d8().get()) wasmJs.d8()
                if (data.nodejs().get()) wasmJs.nodejs()
                kotlin.sourceSets.named(WASM_JS_MAIN).configure { sourceSet: KotlinSourceSet ->
                    sourceSet.configureDependencies(data.main())
                }
                kotlin.sourceSets.named(WASM_JS_TEST).configure { sourceSet: KotlinSourceSet ->
                    sourceSet.configureDependencies(data.test())
                }
            }
        }
    }

    companion object {
        const val NAME: String = "js"
        const val PATH: String = "hubdle.kotlin.multiplatform.wasm.js"
        private const val KOTLIN_MULTIPLATFORM_PLUGIN_ID: String =
            "org.jetbrains.kotlin.multiplatform"
        private const val WASM_JS_MAIN: String = "wasmJsMain"
        private const val WASM_JS_TEST: String = "wasmJsTest"
    }
}
