package hubdle.declarative.config.documentation.readme

import hubdle.declarative.config.documentation.isHubdleConfigDocumentationEnabled
import hubdle.declarative.config.documentation.readme.dsl.HubdleConfigDocumentationReadme
import hubdle.platform.isEnabled
import org.gradle.api.xdl.ReactionScope

public fun HubdleConfigDocumentationReadme?.isEffectivelyEnabled(scope: ReactionScope): Boolean =
    isEnabled(parentEnabled = scope.isHubdleConfigDocumentationEnabled, default = true)

public val ReactionScope.isHubdleConfigDocumentationReadmeEnabled: Boolean
    get() =
        ancestor(HubdleConfigDocumentationReadme::class.java)
            .orElse(null)
            .isEffectivelyEnabled(this)
