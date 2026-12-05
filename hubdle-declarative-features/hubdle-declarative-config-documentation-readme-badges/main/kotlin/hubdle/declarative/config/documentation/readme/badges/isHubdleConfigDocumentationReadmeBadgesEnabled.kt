package hubdle.declarative.config.documentation.readme.badges

import hubdle.declarative.config.documentation.readme.badges.dsl.HubdleConfigDocumentationReadmeBadges
import hubdle.declarative.config.documentation.readme.isHubdleConfigDocumentationReadmeEnabled
import hubdle.platform.isEnabled
import org.gradle.api.xdl.ReactionScope

public fun HubdleConfigDocumentationReadmeBadges?.isEffectivelyEnabled(
    scope: ReactionScope
): Boolean =
    isEnabled(parentEnabled = scope.isHubdleConfigDocumentationReadmeEnabled, default = true)

public val ReactionScope.isHubdleConfigDocumentationReadmeBadgesEnabled: Boolean
    get() =
        ancestor(HubdleConfigDocumentationReadmeBadges::class.java)
            .orElse(null)
            .isEffectivelyEnabled(this)
