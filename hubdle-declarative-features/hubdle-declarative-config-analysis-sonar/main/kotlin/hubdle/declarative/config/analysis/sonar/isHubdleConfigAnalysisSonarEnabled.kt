package hubdle.declarative.config.analysis.sonar

import hubdle.declarative.config.analysis.isHubdleConfigAnalysisEnabled
import hubdle.declarative.config.analysis.sonar.dsl.HubdleConfigAnalysisSonar
import hubdle.platform.isEnabled
import org.gradle.api.xdl.ReactionScope

public fun HubdleConfigAnalysisSonar?.isEffectivelyEnabled(scope: ReactionScope): Boolean =
    isEnabled(parentEnabled = scope.isHubdleConfigAnalysisEnabled, default = true)

public val ReactionScope.isHubdleConfigAnalysisSonarEnabled: Boolean
    get() = ancestor(HubdleConfigAnalysisSonar::class.java).orElse(null).isEffectivelyEnabled(this)
