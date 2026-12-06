package hubdle.platform

import org.gradle.api.Project
import org.gradle.api.plugins.ExtraPropertiesExtension
import org.gradle.api.provider.Provider

public fun Project.setHubdleValue(name: String, value: String) {
    hubdleValues.values[name] = value
}

public fun Project.hubdleValue(name: String): Provider<String> {
    val values: HubdleValues = hubdleValues
    return provider { values.values[name] ?: findPropertyOrEnvironmentVariable(name, name) }
}

private class HubdleValues {
    val values: MutableMap<String, String> = mutableMapOf()
}

private val Project.hubdleValues: HubdleValues
    get() {
        val extra: ExtraPropertiesExtension = extensions.extraProperties
        val existing: HubdleValues? =
            if (extra.has(HUBDLE_VALUES)) extra.get(HUBDLE_VALUES) as? HubdleValues else null
        return existing
            ?: HubdleValues().also { values: HubdleValues -> extra.set(HUBDLE_VALUES, values) }
    }

private const val HUBDLE_VALUES: String = "hubdle.values"
