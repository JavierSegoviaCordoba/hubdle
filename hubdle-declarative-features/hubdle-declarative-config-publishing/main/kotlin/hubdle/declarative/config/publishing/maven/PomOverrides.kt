package hubdle.declarative.config.publishing.maven

import hubdle.platform.findPropertyOrEnvironmentVariable
import org.gradle.api.Project
import org.gradle.api.plugins.ExtraPropertiesExtension
import org.gradle.api.provider.Provider

internal class PomOverrides {
    val values: MutableMap<String, String> = mutableMapOf()
}

internal val Project.pomOverrides: PomOverrides
    get() {
        val extra: ExtraPropertiesExtension = extensions.extraProperties
        val existing: PomOverrides? =
            if (extra.has(POM_OVERRIDES)) extra.get(POM_OVERRIDES) as? PomOverrides else null
        return existing
            ?: PomOverrides().also { overrides: PomOverrides ->
                extra.set(POM_OVERRIDES, overrides)
            }
    }

internal fun Project.pomValue(name: String): Provider<String> {
    val overrides: PomOverrides = pomOverrides
    return provider { overrides.values[name] ?: findPropertyOrEnvironmentVariable(name, name) }
}

private const val POM_OVERRIDES: String = "hubdle.publishing.maven.pom"
