package hubdle.declarative.kotlin.gradle

import hubdle.declarative.kotlin.gradle.dsl.HubdleKotlinGradleLibraryFeatures
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinGradleLibraryFeaturesReaction :
    Reaction<HubdleKotlinGradleLibraryFeatures, Project> {

    override fun on(
        data: HubdleKotlinGradleLibraryFeatures,
        project: Project,
        scope: ReactionScope,
    ) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureGradleJvmFeatures(
                feature = data,
                path = PATH,
                jvmVersion = data.jvmVersion(),
                jvmToolchain = data.jvmToolchain(),
            )
        }
    }

    companion object {
        const val NAME: String = FEATURES
        const val PATH: String = "hubdle.kotlin.gradleLibrary.features"
    }
}
