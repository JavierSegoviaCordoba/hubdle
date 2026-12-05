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
import org.gradle.api.logging.LogLevel.LIFECYCLE
import org.gradle.api.xdl.ReactionScope

private const val HUBDLE_PATH: String = "hubdle"

internal fun Project.isEnabled(enabled: Enabled): Boolean =
    when (enabled) {
        is Enabled.BoolValue -> enabled.value()
        is GradleProperty -> {
            val name: String = enabled.value().get()
            findGradleProperty(name)?.toBooleanValue(name) ?: enabled.enabled().get()
        }
        is EnvironmentVariable -> {
            val name: String = enabled.value().get()
            findEnvironmentVariable(name)?.toBooleanValue(name) ?: enabled.enabled().get()
        }
        is PropertyOrEnvironmentVariable -> {
            val property: String = enabled.property().get()
            val variable: String = enabled.variable().orNull ?: property
            findPropertyOrEnvironmentVariable(property, variable)?.toBooleanValue(property)
                ?: enabled.enabled().get()
        }
    }

public fun Project.isFeatureEnabled(
    feature: HubdleFeature,
    path: String,
    parentEnabled: Boolean,
): Boolean {
    val name: String = "$path.enabled"
    val enabledOverride: Boolean? =
        findPropertyOrEnvironmentVariable(name, name)?.toBooleanValue(name)
    return parentEnabled && (enabledOverride ?: isEnabled(feature.enabled().get()))
}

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
    val name: String = HubdleProperties.Logging.Enabled
    val loggingOverride: Boolean? =
        findPropertyOrEnvironmentVariable(name, name)?.toBooleanValue(name)
    val loggingEnabled: Boolean = loggingOverride ?: isEnabled(feature.loggingEnabled().get())
    if (loggingEnabled) {
        val label: String = "[HUBDLE|$featureName]".ansiColor(Cyan)
        val content: String = message().ansiColor(Yellow)
        logger.log(LIFECYCLE, "$label $content")
    }
}
