package hubdle.declarative.kotlin

import hubdle.declarative.kotlin.dsl.HubdleKotlin
import hubdle.platform.isEnabled
import hubdle.platform.isHubdleEnabled
import org.gradle.api.xdl.ReactionScope

public fun HubdleKotlin?.isEffectivelyEnabled(scope: ReactionScope): Boolean =
    isEnabled(parentEnabled = scope.isHubdleEnabled, default = false)

public val ReactionScope.isHubdleKotlinEnabled: Boolean
    get() = ancestor(HubdleKotlin::class.java).orElse(null).isEffectivelyEnabled(this)
