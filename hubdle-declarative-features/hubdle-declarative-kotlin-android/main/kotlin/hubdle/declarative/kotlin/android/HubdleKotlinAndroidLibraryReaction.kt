package hubdle.declarative.kotlin.android

import com.android.build.api.dsl.LibraryExtension
import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroid
import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroidLibrary
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinAndroidLibraryReaction : Reaction<HubdleKotlinAndroidLibrary, Project> {

    override fun on(data: HubdleKotlinAndroidLibrary, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val android: HubdleKotlinAndroid =
                scope.ancestor(HubdleKotlinAndroid::class.java).orElseThrow()
            project.pluginManager.apply(ANDROID_LIBRARY_PLUGIN_ID)
            val library: LibraryExtension =
                project.extensions.getByType(LibraryExtension::class.java)
            project.configureAndroid(library, android, data.main(), data.test())
        }
    }

    companion object {
        const val NAME: String = "library"
        const val PATH: String = "hubdle.kotlin.android.library"
        private const val ANDROID_LIBRARY_PLUGIN_ID: String = "com.android.library"
    }
}
