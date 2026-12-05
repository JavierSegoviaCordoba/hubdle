package hubdle.declarative.config.documentation

import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentation
import hubdle.declarative.config.isHubdleConfigEnabled
import hubdle.platform.isEnabled
import org.gradle.api.xdl.ReactionScope

public fun HubdleConfigDocumentation?.isEffectivelyEnabled(scope: ReactionScope): Boolean =
    isEnabled(parentEnabled = scope.isHubdleConfigEnabled, default = true)

public val ReactionScope.isHubdleConfigDocumentationEnabled: Boolean
    get() = ancestor(HubdleConfigDocumentation::class.java).orElse(null).isEffectivelyEnabled(this)
