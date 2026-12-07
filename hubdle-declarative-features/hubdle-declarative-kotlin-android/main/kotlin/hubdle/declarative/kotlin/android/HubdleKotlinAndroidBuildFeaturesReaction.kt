package hubdle.declarative.kotlin.android

import com.android.build.api.dsl.BuildFeatures
import com.android.build.api.dsl.CommonExtension
import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroidBuildFeatures
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinAndroidBuildFeaturesReaction :
    Reaction<HubdleKotlinAndroidBuildFeatures, Project> {

    override fun on(
        data: HubdleKotlinAndroidBuildFeatures,
        project: Project,
        scope: ReactionScope,
    ) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.withAndroid { android: CommonExtension ->
                val isApplication: Boolean = project.isAndroidApplication
                val buildFeatures: BuildFeatures = android.buildFeatures
                buildFeatures.aidl = data.aidl().getOrElse(isApplication)
                buildFeatures.buildConfig = data.buildConfig().getOrElse(isApplication)
                buildFeatures.compose = data.compose().get()
                buildFeatures.resValues = data.resValues().getOrElse(isApplication)
                buildFeatures.shaders = data.shaders().get()
                buildFeatures.viewBinding = data.viewBinding().get()
                project.logLifecycle(data, NAME) {
                    "Project '${project.path}' sets the build features aidl=${buildFeatures.aidl}, " +
                        "buildConfig=${buildFeatures.buildConfig}, " +
                        "compose=${buildFeatures.compose}, resValues=${buildFeatures.resValues}, " +
                        "shaders=${buildFeatures.shaders}, viewBinding=${buildFeatures.viewBinding}"
                }
            }
        }
    }

    companion object {
        const val NAME: String = "buildFeatures"
        const val PATH: String = "hubdle.kotlin.android.features.buildFeatures"
    }
}
