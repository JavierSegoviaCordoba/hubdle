package hubdle.platform

import com.javiersc.kotlin.stdlib.AnsiColor.Foreground.Cyan
import com.javiersc.kotlin.stdlib.AnsiColor.Foreground.Yellow
import com.javiersc.kotlin.stdlib.ansiColor
import hubdle.platform.dsl.Hubdle
import hubdle.platform.dsl.HubdleFeature
import org.gradle.api.Project
import org.gradle.api.logging.LogLevel.LIFECYCLE
import org.gradle.api.xdl.ReactionScope

private const val HUBDLE_PATH: String = "hubdle"

public fun Project.isFeatureEnabled(
    feature: HubdleFeature,
    path: String,
    parentEnabled: Boolean,
): Boolean {
    val name: String = "$path.enabled"
    val enabledOverride: Boolean? =
        findPropertyOrEnvironmentVariable(name, name)?.toBooleanValue(name)
    return parentEnabled && (enabledOverride ?: feature.enabled().get())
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
    if (loggingOverride ?: feature.loggingEnabled().get()) {
        val label: String = "[HUBDLE|$featureName]".ansiColor(Cyan)
        val content: String = message().ansiColor(Yellow)
        logger.log(LIFECYCLE, "$label $content")
    }
}
