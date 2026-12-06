package hubdle.declarative.config.publishing.maven

import com.vanniktech.maven.publish.MavenPublishBaseExtension
import hubdle.declarative.config.publishing.CheckIsSemverTask
import hubdle.declarative.config.publishing.PUBLISH_TO_MAVEN_LOCAL_TEST
import hubdle.declarative.config.versioning.isTagPrefixProject
import hubdle.platform.HubdleProperties
import hubdle.platform.hubdleValue
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.artifacts.repositories.ArtifactRepository
import org.gradle.api.artifacts.repositories.MavenArtifactRepository
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPom
import org.gradle.api.publish.maven.MavenPomDeveloper
import org.gradle.api.publish.maven.MavenPomDeveloperSpec
import org.gradle.api.publish.maven.MavenPomLicense
import org.gradle.api.publish.maven.MavenPomLicenseSpec
import org.gradle.api.publish.maven.MavenPomScm

internal fun Project.configureMavenPublishing(repositories: List<MavenRepository>) {
    for (pluginId: String in PUBLISHABLE_PLUGIN_IDS) {
        pluginManager.withPlugin(pluginId) { _: AppliedPlugin ->
            applyMavenPublishing(repositories)
        }
    }
}

private fun Project.applyMavenPublishing(repositories: List<MavenRepository>) {
    if (!pluginManager.hasPlugin(VANNIKTECH_MAVEN_PUBLISH_PLUGIN_ID)) {
        pluginManager.apply(MAVEN_PUBLISH_PLUGIN_ID)
        pluginManager.apply(VANNIKTECH_MAVEN_PUBLISH_PLUGIN_ID)
        extensions.configure(MavenPublishBaseExtension::class.java) {
            mavenPublishing: MavenPublishBaseExtension ->
            mavenPublishing.publishToMavenCentral()
            mavenPublishing.pom { pom: MavenPom -> configurePom(pom) }
        }
        configureRepositories(repositories)
        configurePublishOnlySemver()
    }
}

private fun Project.configurePom(pom: MavenPom) {
    pom.name.convention(hubdleValue(HubdleProperties.Pom.Name))
    pom.description.convention(hubdleValue(HubdleProperties.Pom.Description))
    pom.url.convention(hubdleValue(HubdleProperties.Pom.Url))
    pom.licenses { licenses: MavenPomLicenseSpec ->
        licenses.license { license: MavenPomLicense ->
            license.name.convention(hubdleValue(HubdleProperties.Pom.LicenseName))
            license.url.convention(hubdleValue(HubdleProperties.Pom.LicenseUrl))
        }
    }
    pom.developers { developers: MavenPomDeveloperSpec ->
        developers.developer { developer: MavenPomDeveloper ->
            developer.id.convention(hubdleValue(HubdleProperties.Pom.DeveloperId))
            developer.name.convention(hubdleValue(HubdleProperties.Pom.DeveloperName))
            developer.email.convention(hubdleValue(HubdleProperties.Pom.DeveloperEmail))
        }
    }
    pom.scm { scm: MavenPomScm ->
        scm.url.convention(hubdleValue(HubdleProperties.Pom.ScmUrl))
        scm.connection.convention(hubdleValue(HubdleProperties.Pom.ScmConnection))
        scm.developerConnection.convention(hubdleValue(HubdleProperties.Pom.ScmDeveloperConnection))
    }
}

private fun Project.configureRepositories(repositories: List<MavenRepository>) {
    val publishing: PublishingExtension = extensions.getByType(PublishingExtension::class.java)
    for (repository: MavenRepository in repositories) {
        publishing.repositories.maven { maven: MavenArtifactRepository ->
            maven.name = repository.name
            maven.url = uri(repository.url)
        }
    }
    publishing.repositories.configureEach { repository: ArtifactRepository ->
        val aggregate: String? = AGGREGATE_PUBLISH_TASKS[repository.name]
        if (aggregate != null) {
            val publishAll: String =
                "publishAllPublicationsTo${repository.name.replaceFirstChar(Char::uppercaseChar)}Repository"
            tasks.register(aggregate) { task: Task ->
                task.group = PUBLISHING_GROUP
                task.dependsOn(publishAll)
            }
        }
    }
}

private fun Project.configurePublishOnlySemver() {
    tasks
        .named { name: String -> name.startsWith(PUBLISH) }
        .configureEach { task: Task ->
            task.enabled = isTagPrefixProject()
            task.dependsOn(CheckIsSemverTask.NAME)
        }
}

private val PUBLISHABLE_PLUGIN_IDS: List<String> =
    listOf(
        "com.android.library",
        "org.jetbrains.kotlin.jvm",
        "org.jetbrains.kotlin.multiplatform",
        "version-catalog",
    )
private const val MAVEN_PUBLISH_PLUGIN_ID: String = "maven-publish"
private const val VANNIKTECH_MAVEN_PUBLISH_PLUGIN_ID: String = "com.vanniktech.maven.publish"
private const val PUBLISH: String = "publish"
private const val PUBLISHING_GROUP: String = "publishing"
private val AGGREGATE_PUBLISH_TASKS: Map<String, String> =
    mapOf(
        "mavenLocalTest" to PUBLISH_TO_MAVEN_LOCAL_TEST,
        "mavenLocalBuildTest" to "publishToMavenLocalBuildTest",
    )
