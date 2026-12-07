package hubdle.declarative.kotlin.android

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin

internal fun Project.withAndroid(action: (CommonExtension) -> Unit) {
    for (pluginId: String in ANDROID_PLUGIN_IDS) {
        pluginManager.withPlugin(pluginId) { _: AppliedPlugin ->
            action(extensions.getByType(CommonExtension::class.java))
        }
    }
}

internal val Project.isAndroidApplication: Boolean
    get() = pluginManager.hasPlugin(ANDROID_APPLICATION_PLUGIN_ID)

private const val ANDROID_APPLICATION_PLUGIN_ID: String = "com.android.application"

private val ANDROID_PLUGIN_IDS: List<String> =
    listOf(ANDROID_APPLICATION_PLUGIN_ID, "com.android.library")
