package hubdle.declarative.kotlin.features.buildkonfig

import com.codingfeline.buildkonfig.compiler.FieldSpec
import com.codingfeline.buildkonfig.gradle.BuildKonfigExtension
import com.codingfeline.buildkonfig.gradle.TargetConfigDsl
import hubdle.declarative.kotlin.features.dsl.BuildKonfigField
import hubdle.declarative.kotlin.features.dsl.BuildKonfigFieldType
import hubdle.declarative.kotlin.features.dsl.HubdleKotlinFeaturesBuildKonfig
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinFeaturesBuildKonfigReaction :
    Reaction<HubdleKotlinFeaturesBuildKonfig, Project> {

    override fun on(data: HubdleKotlinFeaturesBuildKonfig, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            for (pluginId: String in BUILD_KONFIG_KOTLIN_PLUGIN_IDS) {
                project.pluginManager.withPlugin(pluginId) { _: AppliedPlugin ->
                    project.pluginManager.apply(BUILD_KONFIG_PLUGIN_ID)
                }
            }
            project.pluginManager.withPlugin(BUILD_KONFIG_PLUGIN_ID) { _: AppliedPlugin ->
                project.extensions.configure(BuildKonfigExtension::class.java) {
                    buildKonfig: BuildKonfigExtension ->
                    buildKonfig.configure(data)
                }
            }
        }
    }

    private fun BuildKonfigExtension.configure(data: HubdleKotlinFeaturesBuildKonfig) {
        val packageName: String? = data.packageName().orNull
        val objectName: String? = data.objectName().orNull
        val fields: List<BuildKonfigField> = data.fields().orNull.orEmpty()
        if (packageName != null) this.packageName.set(packageName)
        if (objectName != null) this.objectName.set(objectName)
        if (fields.isNotEmpty()) {
            defaultConfigs { config: TargetConfigDsl ->
                for (field: BuildKonfigField in fields) {
                    config.buildConfigField(
                        field.type().get().toFieldSpecType(),
                        field.name().get(),
                        field.value().get(),
                    )
                }
            }
        }
    }

    companion object {
        const val NAME: String = "buildKonfig"
        const val PATH: String = "hubdle.kotlin.features.buildKonfig"
        private const val BUILD_KONFIG_PLUGIN_ID: String = "com.codingfeline.buildkonfig"
        private val BUILD_KONFIG_KOTLIN_PLUGIN_IDS: List<String> =
            listOf("org.jetbrains.kotlin.jvm", "org.jetbrains.kotlin.multiplatform")
    }
}

private fun BuildKonfigFieldType.toFieldSpecType(): FieldSpec.Type =
    when (this) {
        BuildKonfigFieldType.string -> FieldSpec.Type.STRING
        BuildKonfigFieldType.int_ -> FieldSpec.Type.INT
        BuildKonfigFieldType.long_ -> FieldSpec.Type.LONG
        BuildKonfigFieldType.float_ -> FieldSpec.Type.FLOAT
        BuildKonfigFieldType.boolean_ -> FieldSpec.Type.BOOLEAN
    }
