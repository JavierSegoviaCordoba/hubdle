package hubdle.declarative.kotlin.multiplatform

import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformJvmAndAndroid
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal class HubdleKotlinMultiplatformJvmAndAndroidReaction :
    Reaction<HubdleKotlinMultiplatformJvmAndAndroid, Project> {

    override fun on(
        data: HubdleKotlinMultiplatformJvmAndAndroid,
        project: Project,
        scope: ReactionScope,
    ) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.withKotlinMultiplatform { kotlin: KotlinMultiplatformExtension ->
                kotlin.sourceSets.configureEach { sourceSet: KotlinSourceSet ->
                    val directory: String? = DIRECTORIES[sourceSet.name]
                    if (directory != null) {
                        sourceSet.kotlin.srcDir("$NAME/$directory/$KOTLIN")
                        sourceSet.resources.srcDir("$NAME/$directory/$RESOURCES")
                    }
                }
            }
        }
    }

    companion object {
        const val NAME: String = "jvmAndAndroid"
        const val PATH: String = "hubdle.kotlin.multiplatform.jvmAndAndroid"
        private const val KOTLIN: String = "kotlin"
        private const val RESOURCES: String = "resources"
        private const val MAIN: String = "main"
        private const val TEST: String = "test"
        private val DIRECTORIES: Map<String, String> =
            mapOf(
                "androidMain" to MAIN,
                "androidHostTest" to TEST,
                "jvmMain" to MAIN,
                "jvmTest" to TEST,
            )
    }
}
