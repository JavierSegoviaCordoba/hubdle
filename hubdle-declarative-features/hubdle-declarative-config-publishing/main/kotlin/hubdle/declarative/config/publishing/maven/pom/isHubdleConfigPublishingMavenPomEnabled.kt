package hubdle.declarative.config.publishing.maven.pom

import hubdle.declarative.config.publishing.dsl.HubdleConfigPublishingMavenPom
import hubdle.declarative.config.publishing.maven.isHubdleConfigPublishingMavenEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigPublishingMavenPom.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigPublishingMavenPomReaction.PATH,
        parentEnabled = scope.isHubdleConfigPublishingMavenEnabled(project),
    )
