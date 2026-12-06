package hubdle.declarative.config.publishing

import com.javiersc.gradle.version.GradleVersion
import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider

@CacheableTask
internal abstract class CheckIsSemverTask @Inject constructor(objects: ObjectFactory) :
    DefaultTask() {

    init {
        group = "publishing"
        description = "Checks that the version is a semantic version before publishing it"
    }

    @get:Input
    val hasPublishToMavenLocalTest: Property<Boolean> = objects.property(Boolean::class.java)

    @get:Input val publishNonSemver: Property<Boolean> = objects.property(Boolean::class.java)

    @get:Input val version: Property<String> = objects.property(String::class.java)

    @TaskAction
    fun run() {
        val version: String = version.get()
        val isSignificant: Boolean = GradleVersion.significantRegex.matches(version)
        val isPublishException: Boolean = publishNonSemver.get() || hasPublishToMavenLocalTest.get()
        check(isSignificant || isPublishException) {
            """
            |Only semantic versions can be published (current: $version)
            |Use `"-Ppublishing.nonSemver=true"` to force the publication """
                .trimMargin()
        }
    }

    companion object {
        const val NAME: String = "checkIsSemver"

        fun register(project: Project): TaskProvider<CheckIsSemverTask> =
            project.tasks.register(NAME, CheckIsSemverTask::class.java) { task: CheckIsSemverTask ->
                val taskNames: List<String> = project.gradle.startParameter.taskNames
                task.hasPublishToMavenLocalTest.set(PUBLISH_TO_MAVEN_LOCAL_TEST in taskNames)
                task.version.set(project.provider { "${project.version}" })
            }
    }
}

internal const val PUBLISH_TO_MAVEN_LOCAL_TEST: String = "publishToMavenLocalTest"
