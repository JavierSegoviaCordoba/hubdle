package hubdle.platform

import com.javiersc.kotlin.stdlib.AnsiColor.Foreground.Cyan
import com.javiersc.kotlin.stdlib.AnsiColor.Foreground.Yellow
import com.javiersc.kotlin.stdlib.ansiColor
import hubdle.platform.dsl.Hubdle
import hubdle.platform.dsl.HubdleFeature
import org.gradle.api.Project
import org.gradle.api.logging.LogLevel.LIFECYCLE
import org.gradle.api.xdl.ReactionScope

public fun isFeatureEnabled(feature: HubdleFeature, parentEnabled: Boolean): Boolean =
    parentEnabled && feature.enabled().get()

public fun Hubdle.isEffectivelyEnabled(): Boolean =
    isFeatureEnabled(feature = this, parentEnabled = true)

public fun ReactionScope.isHubdleEnabled(): Boolean =
    ancestor(Hubdle::class.java).map(Hubdle::isEffectivelyEnabled).orElse(false)

public fun Project.logLifecycle(
    feature: HubdleFeature,
    featureName: String,
    message: () -> String,
) {
    val loggingOverride: Boolean? =
        providers.gradleProperty(HubdleProperties.Logging.Enabled).orNull?.toBooleanStrict()
    if (loggingOverride ?: feature.loggingEnabled().get()) {
        val label: String = "[HUBDLE|$featureName]".ansiColor(Cyan)
        val content: String = message().ansiColor(Yellow)
        logger.log(LIFECYCLE, "$label $content")
    }
}
