package hubdle.declarative.config.publishing.signing

import hubdle.declarative.config.publishing.dsl.HubdleConfigPublishingSigning
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleConfigPublishingSigningReaction :
    Reaction<HubdleConfigPublishingSigning, Project> {

    override fun on(data: HubdleConfigPublishingSigning, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val defaults: Signing = project.defaultSigning()
            val signing: Signing =
                Signing(
                    gnupgKey = data.gnupgKey().orNull ?: defaults.gnupgKey,
                    gnupgPassphrase = data.gnupgPassphrase().orNull ?: defaults.gnupgPassphrase,
                    shouldSign = data.shouldSign().orNull ?: defaults.shouldSign,
                )
            project.configureSigning(signing)
        }
    }

    companion object {
        const val NAME: String = "signing"
        const val PATH: String = "hubdle.config.publishing.signing"
    }
}
