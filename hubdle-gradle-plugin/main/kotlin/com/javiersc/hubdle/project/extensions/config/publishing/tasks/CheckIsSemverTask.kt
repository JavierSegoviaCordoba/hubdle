package com.javiersc.hubdle.project.extensions.config.publishing.tasks

import PUBLISH_TO_MAVEN_LOCAL_TEST
import com.javiersc.hubdle.project.extensions.config.publishing.HubdleConfigPublishingExtension
import com.javiersc.hubdle.project.extensions.config.publishing.isSignificantSemver
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction
import org.gradle.kotlin.dsl.register

@CacheableTask
public abstract class CheckIsSemverTask : DefaultTask() {

    @get:Input public abstract val hasPublishToMavenLocalTest: Property<Boolean>

    @get:Input public abstract val publishNonSemver: Property<Boolean>

    @get:Input public abstract val versionIsSignificant: Property<Boolean>

    @get:Input public abstract val version: Property<String>

    @TaskAction
    public fun run() {
        checkIsSemver(
            version = version.get(),
            versionIsSignificant = versionIsSignificant.get(),
            publishNonSemver = publishNonSemver.get(),
            hasPublishToMavenLocalTest = hasPublishToMavenLocalTest.get(),
        )
    }

    public companion object {

        public const val NAME: String = "checkIsSemver"

        internal fun register(publishing: HubdleConfigPublishingExtension) {
            val project: Project = publishing.project
            project.tasks.register<CheckIsSemverTask>(NAME).configure { task ->
                val publishToMavenLocalTestPath: String =
                    project.absoluteProjectPath(PUBLISH_TO_MAVEN_LOCAL_TEST)
                val hasPublishToMavenLocalTest: Provider<Boolean> = project.provider {
                    project.gradle.taskGraph.hasTask(publishToMavenLocalTestPath)
                }

                task.hasPublishToMavenLocalTest.set(hasPublishToMavenLocalTest)
                task.publishNonSemver.set(publishing.publishNonSemver)
                task.versionIsSignificant.set(project.provider { project.isSignificantSemver })
                task.version.set(project.provider { "${project.version}" })
            }
        }
    }
}

/**
 * Throws if [version] is not significant (see `isSignificantSemver`), unless the publication of
 * other versions is forced with `publishing.nonSemver` or it is a `publishToMavenLocalTest` one.
 */
internal fun checkIsSemver(
    version: String,
    versionIsSignificant: Boolean,
    publishNonSemver: Boolean,
    hasPublishToMavenLocalTest: Boolean,
) {
    val isPublishException: Boolean = publishNonSemver || hasPublishToMavenLocalTest
    check(versionIsSignificant || isPublishException) {
        """
        |Only semantic versions can be published (current: $version)
        |Use `"-Ppublishing.nonSemver=true"` to force the publication """
            .trimMargin()
    }
}
