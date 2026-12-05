package hubdle.declarative.config

import hubdle.declarative.config.dsl.HubdleConfig
import hubdle.platform.isEnabled
import hubdle.platform.isHubdleEnabled
import org.gradle.api.xdl.ReactionScope

public fun HubdleConfig?.isEffectivelyEnabled(scope: ReactionScope): Boolean =
    isEnabled(parentEnabled = scope.isHubdleEnabled, default = true)

public val ReactionScope.isHubdleConfigEnabled: Boolean
    get() = ancestor(HubdleConfig::class.java).orElse(null).isEffectivelyEnabled(this)
