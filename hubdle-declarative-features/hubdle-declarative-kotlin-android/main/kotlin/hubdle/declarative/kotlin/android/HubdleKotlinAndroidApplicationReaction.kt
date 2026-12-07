package hubdle.declarative.kotlin.android

import com.android.build.api.dsl.ApplicationExtension
import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroid
import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroidApplication
import hubdle.platform.androidNamespace
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinAndroidApplicationReaction :
    Reaction<HubdleKotlinAndroidApplication, Project> {

    override fun on(data: HubdleKotlinAndroidApplication, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val android: HubdleKotlinAndroid =
                scope.ancestor(HubdleKotlinAndroid::class.java).orElseThrow()
            project.pluginManager.apply(ANDROID_APPLICATION_PLUGIN_ID)
            val application: ApplicationExtension =
                project.extensions.getByType(ApplicationExtension::class.java)
            project.configureAndroid(application, android, data.main(), data.test())
            application.defaultConfig.applicationId =
                data
                    .applicationId()
                    .orElse(android.namespace())
                    .orElse(project.androidNamespace())
                    .get()
            application.defaultConfig.versionCode = data.versionCode().get()
            application.defaultConfig.versionName = data.versionName().get()
        }
    }

    companion object {
        const val NAME: String = "application"
        const val PATH: String = "hubdle.kotlin.android.application"
        private const val ANDROID_APPLICATION_PLUGIN_ID: String = "com.android.application"
    }
}
