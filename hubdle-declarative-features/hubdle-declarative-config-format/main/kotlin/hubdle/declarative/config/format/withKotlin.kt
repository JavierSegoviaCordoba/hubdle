package hubdle.declarative.config.format

import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin

private val KOTLIN_PLUGIN_IDS: List<String> =
    listOf(
        "org.jetbrains.kotlin.android",
        "org.jetbrains.kotlin.jvm",
        "org.jetbrains.kotlin.multiplatform",
    )

internal fun Project.withKotlin(action: () -> Unit) {
    for (pluginId: String in KOTLIN_PLUGIN_IDS) {
        pluginManager.withPlugin(pluginId) { _: AppliedPlugin -> action() }
    }
}
