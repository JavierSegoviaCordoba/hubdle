package hubdle.declarative.config.documentation.changelog

import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.file.ProjectLayout
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider

@CacheableTask
internal abstract class GenerateChangelogHtmlTask
@Inject
constructor(objects: ObjectFactory, layout: ProjectLayout) : DefaultTask() {

    init {
        group = CHANGELOG_GROUP
        description = "Generates the HTML of the current version of the changelog"
    }

    @get:Input val html: Property<String> = objects.property(String::class.java)

    @get:OutputFile
    val htmlFile: RegularFileProperty =
        objects.fileProperty().convention(layout.buildDirectory.file(CHANGELOG_HTML_FILE_PATH))

    @TaskAction
    fun run() {
        htmlFile.get().asFile.writeText(html.get())
    }

    companion object {
        const val NAME: String = "generateChangelogHtml"

        fun register(project: Project): TaskProvider<GenerateChangelogHtmlTask> =
            project.tasks.register(NAME, GenerateChangelogHtmlTask::class.java)
    }
}

private const val CHANGELOG_HTML_FILE_PATH: String = "generated/changelog/CHANGELOG.html"
