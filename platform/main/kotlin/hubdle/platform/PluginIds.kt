package hubdle.platform

import org.gradle.api.Project

public enum class PluginIds(public val id: String) {
    Sonarqube("org.sonarqube")
}

public fun Project.applyPlugin(pluginId: PluginIds) {
    pluginManager.apply(pluginId.id)
}
