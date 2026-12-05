package hubdle.platform

import com.javiersc.kotlin.stdlib.AnsiColor.Foreground.Cyan
import com.javiersc.kotlin.stdlib.AnsiColor.Foreground.Yellow
import com.javiersc.kotlin.stdlib.ansiColor
import hubdle.platform.dsl.Hubdle
import hubdle.platform.dsl.HubdleFeature
import org.gradle.api.Project
import org.gradle.api.logging.LogLevel.LIFECYCLE
import org.gradle.api.xdl.ReactionScope

public fun HubdleFeature?.isEnabled(parentEnabled: Boolean, default: Boolean): Boolean =
    parentEnabled && (this?.enabled()?.orNull ?: default)

public val Hubdle?.isHubdleEnabled: Boolean
    get() = isEnabled(parentEnabled = true, default = true)

public val ReactionScope.isHubdleEnabled: Boolean
    get() = ancestor(Hubdle::class.java).orElse(null).isHubdleEnabled

public fun Project.logLifecycle(
    feature: HubdleFeature?,
    featureName: String,
    message: () -> String,
) {
    val hubdleLoggingEnabled: Boolean =
        providers
            .gradleProperty(HubdleProperties.Logging.Enabled)
            .map(String::toBooleanStrictOrNull)
            .orNull ?: false
    val loggingEnabled: Boolean = feature?.loggingEnabled()?.orNull ?: hubdleLoggingEnabled
    if (loggingEnabled) {
        val label: String = "[HUBDLE|$featureName]".ansiColor(Cyan)
        val content: String = message().ansiColor(Yellow)
        logger.log(LIFECYCLE, "$label $content")
    }
}
