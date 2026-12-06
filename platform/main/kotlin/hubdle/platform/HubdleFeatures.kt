package hubdle.platform

import com.javiersc.kotlin.stdlib.AnsiColor.Foreground.Cyan
import com.javiersc.kotlin.stdlib.AnsiColor.Foreground.Yellow
import com.javiersc.kotlin.stdlib.ansiColor
import hubdle.platform.dsl.Enabled
import hubdle.platform.dsl.EnvironmentVariable
import hubdle.platform.dsl.GradleProperty
import hubdle.platform.dsl.Hubdle
import hubdle.platform.dsl.HubdleFeature
import hubdle.platform.dsl.PropertyOrEnvironmentVariable
import org.gradle.api.Project
import org.gradle.api.initialization.Settings
import org.gradle.api.logging.LogLevel.LIFECYCLE
import org.gradle.api.logging.Logger
import org.gradle.api.logging.Logging
import org.gradle.api.xdl.ReactionScope

private const val HUBDLE_PATH: String = "hubdle"

private class EnabledLookup(
    val gradleProperty: (name: String) -> String?,
    val environmentVariable: (name: String) -> String?,
    val propertyOrEnvironmentVariable: (property: String, variable: String) -> String?,
)

private val Project.enabledLookup: EnabledLookup
    get() =
        EnabledLookup(
            gradleProperty = ::findGradleProperty,
            environmentVariable = ::findEnvironmentVariable,
            propertyOrEnvironmentVariable = ::findPropertyOrEnvironmentVariable,
        )

private val Settings.enabledLookup: EnabledLookup
    get() =
        EnabledLookup(
            gradleProperty = ::findGradleProperty,
            environmentVariable = ::findEnvironmentVariable,
            propertyOrEnvironmentVariable = ::findPropertyOrEnvironmentVariable,
        )

private fun EnabledLookup.isEnabled(enabled: Enabled): Boolean =
    when (enabled) {
        is Enabled.BoolValue -> enabled.value()
        is GradleProperty -> {
            val name: String = enabled.value().get()
            gradleProperty(name)?.toBooleanValue(name) ?: enabled.enabled().get()
        }
        is EnvironmentVariable -> {
            val name: String = enabled.value().get()
            environmentVariable(name)?.toBooleanValue(name) ?: enabled.enabled().get()
        }
        is PropertyOrEnvironmentVariable -> {
            val property: String = enabled.property().get()
            val variable: String = enabled.variable().orNull ?: property
            propertyOrEnvironmentVariable(property, variable)?.toBooleanValue(property)
                ?: enabled.enabled().get()
        }
    }

private fun EnabledLookup.isFeatureEnabled(
    feature: HubdleFeature,
    path: String,
    parentEnabled: Boolean,
): Boolean {
    val name: String = "$path.enabled"
    val enabledOverride: Boolean? = propertyOrEnvironmentVariable(name, name)?.toBooleanValue(name)
    return parentEnabled && (enabledOverride ?: isEnabled(feature.enabled().get()))
}

private fun EnabledLookup.isLoggingEnabled(feature: HubdleFeature): Boolean {
    val name: String = HubdleProperties.Logging.Enabled
    val loggingOverride: Boolean? = propertyOrEnvironmentVariable(name, name)?.toBooleanValue(name)
    return loggingOverride ?: isEnabled(feature.loggingEnabled().get())
}

internal fun Project.isEnabled(enabled: Enabled): Boolean = enabledLookup.isEnabled(enabled)

public fun Settings.isEnabled(enabled: Enabled): Boolean = enabledLookup.isEnabled(enabled)

public fun Project.isFeatureEnabled(
    feature: HubdleFeature,
    path: String,
    parentEnabled: Boolean,
): Boolean = enabledLookup.isFeatureEnabled(feature, path, parentEnabled)

public fun Settings.isFeatureEnabled(
    feature: HubdleFeature,
    path: String,
    parentEnabled: Boolean,
): Boolean = enabledLookup.isFeatureEnabled(feature, path, parentEnabled)

public fun Hubdle.isEffectivelyEnabled(project: Project): Boolean =
    project.isFeatureEnabled(feature = this, path = HUBDLE_PATH, parentEnabled = true)

public fun ReactionScope.isHubdleEnabled(project: Project): Boolean =
    ancestor(Hubdle::class.java)
        .map { hubdle: Hubdle -> hubdle.isEffectivelyEnabled(project) }
        .orElse(false)

public fun Project.logLifecycle(
    feature: HubdleFeature,
    featureName: String,
    message: () -> String,
) {
    if (enabledLookup.isLoggingEnabled(feature)) logger.logLifecycle(featureName, message)
}

public fun Settings.logLifecycle(
    feature: HubdleFeature,
    featureName: String,
    message: () -> String,
) {
    if (enabledLookup.isLoggingEnabled(feature)) {
        Logging.getLogger(Settings::class.java).logLifecycle(featureName, message)
    }
}

private fun Logger.logLifecycle(featureName: String, message: () -> String) {
    val label: String = "[HUBDLE|$featureName]".ansiColor(Cyan)
    val content: String = message().ansiColor(Yellow)
    log(LIFECYCLE, "$label $content")
}
