package hubdle.declarative.config.publishing.signing

import hubdle.declarative.config.publishing.dsl.HubdleConfigPublishingSigning
import hubdle.declarative.config.publishing.isHubdleConfigPublishingEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigPublishingSigning.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigPublishingSigningReaction.PATH,
        parentEnabled = scope.isHubdleConfigPublishingEnabled(project),
    )
