package hubdle.declarative.config.documentation.readme

import hubdle.declarative.config.documentation.dsl.HubdleConfigDocumentationReadme
import hubdle.declarative.config.documentation.isHubdleConfigDocumentationEnabled
import hubdle.platform.isFeatureEnabled
import org.gradle.api.Project
import org.gradle.api.xdl.ReactionScope

internal fun HubdleConfigDocumentationReadme.isEffectivelyEnabled(
    project: Project,
    scope: ReactionScope,
): Boolean =
    project.isFeatureEnabled(
        feature = this,
        path = HubdleConfigDocumentationReadmeReaction.PATH,
        parentEnabled = scope.isHubdleConfigDocumentationEnabled(project),
    )

internal fun ReactionScope.isHubdleConfigDocumentationReadmeEnabled(project: Project): Boolean =
    ancestor(HubdleConfigDocumentationReadme::class.java)
        .map { feature: HubdleConfigDocumentationReadme ->
            feature.isEffectivelyEnabled(project, this)
        }
        .orElse(false)
