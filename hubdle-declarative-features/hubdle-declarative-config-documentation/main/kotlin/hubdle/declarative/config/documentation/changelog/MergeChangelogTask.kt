package hubdle.declarative.config.documentation.changelog

import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.file.ProjectLayout
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.model.ObjectFactory
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider

@CacheableTask
internal abstract class MergeChangelogTask
@Inject
constructor(objects: ObjectFactory, layout: ProjectLayout) : DefaultTask() {

    init {
        group = CHANGELOG_GROUP
        description = "Merges the pre-release versions of the changelog into their final versions"
    }

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    val changelogFileInput: RegularFileProperty =
        objects.fileProperty().convention(layout.projectDirectory.file(CHANGELOG_FILE_NAME))

    @get:OutputFile
    val changelogFileOutput: RegularFileProperty =
        objects.fileProperty().convention(layout.projectDirectory.file(CHANGELOG_FILE_NAME))

    @TaskAction
    fun run() {
        val changelog: Changelog = Changelog.fromFile(changelogFileInput.get().asFile)
        changelogFileOutput.get().asFile.writeText("${changelog.merged()}")
    }

    companion object {
        const val NAME: String = "mergeChangelog"

        fun register(project: Project): TaskProvider<MergeChangelogTask> =
            project.tasks.register(NAME, MergeChangelogTask::class.java)
    }
}
