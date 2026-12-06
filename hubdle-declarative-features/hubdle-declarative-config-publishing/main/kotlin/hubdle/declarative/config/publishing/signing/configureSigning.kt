package hubdle.declarative.config.publishing.signing

import com.javiersc.gradle.version.GradleVersion
import hubdle.declarative.config.publishing.PUBLISH_TO_MAVEN_LOCAL_TEST
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.tasks.PublishToMavenLocal
import org.gradle.api.publish.maven.tasks.PublishToMavenRepository
import org.gradle.api.tasks.TaskCollection
import org.gradle.plugins.signing.Sign
import org.gradle.plugins.signing.SigningExtension

internal fun Project.configureSigning(signing: Signing) {
    pluginManager.apply(SIGNING_PLUGIN_ID)
    pluginManager.withPlugin(MAVEN_PUBLISH_PLUGIN_ID) { _: AppliedPlugin ->
        extensions.configure(SigningExtension::class.java) { extension: SigningExtension ->
            extension.isRequired = isSigningRequired(signing.shouldSign)
            if (extension.isRequired) {
                if (signing.gnupgKey.isNotEmpty() && signing.gnupgPassphrase.isNotEmpty()) {
                    extension.useInMemoryPgpKeys(signing.gnupgKey, signing.gnupgPassphrase)
                }
                extension.sign(extensions.getByType(PublishingExtension::class.java).publications)
            }
        }
        val signTasks: TaskCollection<Sign> = tasks.withType(Sign::class.java)
        tasks.withType(PublishToMavenRepository::class.java).configureEach {
            task: PublishToMavenRepository ->
            task.mustRunAfter(signTasks)
        }
        tasks.withType(PublishToMavenLocal::class.java).configureEach { task: PublishToMavenLocal ->
            task.mustRunAfter(signTasks)
        }
    }
}

private fun Project.isSigningRequired(shouldSign: Boolean): Boolean {
    val taskNames: List<String> = gradle.startParameter.taskNames
    val hasPublishTask: Boolean = taskNames.any { name: String -> name.startsWith(PUBLISH) }
    val hasPublishToMavenLocalTask: Boolean = taskNames.any { name: String ->
        name in PUBLISH_TO_MAVEN_LOCAL_TASKS
    }
    val version: String = "$version"
    val isSignificantSemver: Boolean =
        !version.endsWith(SNAPSHOT) && GradleVersion.significantRegex.matches(version)
    return (hasPublishTask && !hasPublishToMavenLocalTask && isSignificantSemver) || shouldSign
}

private const val SIGNING_PLUGIN_ID: String = "signing"
private const val MAVEN_PUBLISH_PLUGIN_ID: String = "maven-publish"
private const val PUBLISH: String = "publish"
private const val SNAPSHOT: String = "-SNAPSHOT"
private val PUBLISH_TO_MAVEN_LOCAL_TASKS: Set<String> =
    setOf(
        "publishToMavenLocal",
        PUBLISH_TO_MAVEN_LOCAL_TEST,
        "publishToMavenLocalBuildTest",
        "publishAllPublicationsToMavenLocalTestRepository",
        "publishAllPublicationsToMavenLocalBuildTestRepository",
    )
