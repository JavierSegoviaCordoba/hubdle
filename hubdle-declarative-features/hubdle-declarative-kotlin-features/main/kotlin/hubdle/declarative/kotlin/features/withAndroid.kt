package hubdle.declarative.kotlin.features

import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin

private val ANDROID_PLUGIN_IDS: List<String> =
    listOf(
        "com.android.application",
        "com.android.library",
        "com.android.kotlin.multiplatform.library",
    )

internal fun Project.withAndroid(action: () -> Unit) {
    for (pluginId: String in ANDROID_PLUGIN_IDS) {
        pluginManager.withPlugin(pluginId) { _: AppliedPlugin -> action() }
    }
}
