package hubdle.declarative.config.analysis

import hubdle.declarative.config.analysis.dsl.HubdleConfigAnalysis
import hubdle.declarative.config.isHubdleConfigEnabled
import hubdle.platform.isEnabled
import org.gradle.api.xdl.ReactionScope

public fun HubdleConfigAnalysis?.isEffectivelyEnabled(scope: ReactionScope): Boolean =
    isEnabled(parentEnabled = scope.isHubdleConfigEnabled, default = false)

public val ReactionScope.isHubdleConfigAnalysisEnabled: Boolean
    get() = ancestor(HubdleConfigAnalysis::class.java).orElse(null).isEffectivelyEnabled(this)
