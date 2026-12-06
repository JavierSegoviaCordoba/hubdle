package hubdle.declarative.config.publishing.gradle.portal

import hubdle.declarative.config.publishing.dsl.HubdleConfigPublishingGradlePortal
import hubdle.declarative.config.publishing.isHubdleConfigPublishingEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigPublishingGradlePortal.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigPublishingGradlePortalReaction.PATH,
        parentEnabled = scope.isHubdleConfigPublishingEnabled(project),
    )
