package hubdle.declarative.config.documentation.site

import java.io.File
import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.file.CopySpec
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.FileSystemOperations
import org.gradle.api.file.ProjectLayout
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider

@CacheableTask
internal abstract class BuildSiteTask
@Inject
constructor(
    objects: ObjectFactory,
    layout: ProjectLayout,
    private val fileSystemOperations: FileSystemOperations,
) : DefaultTask() {

    init {
        group = "documentation"
        description = "Builds the site with the MkDocs pages and the API docs"
    }

    @get:Input val projectVersion: Property<String> = objects.property(String::class.java)

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    val dokkaHtml: DirectoryProperty =
        objects.directoryProperty().convention(layout.buildDirectory.dir("dokka/html"))

    @get:OutputDirectory
    val apiDir: DirectoryProperty =
        objects.directoryProperty().convention(layout.buildDirectory.dir("docs/_site/api"))

    @TaskAction
    fun buildSite() {
        val version: String = projectVersion.get()
        val dokkaHtmlDir: File = dokkaHtml.get().asFile.apply(File::mkdirs)
        val apiDirectory: File = apiDir.get().asFile
        if (version.endsWith("-SNAPSHOT")) {
            fileSystemOperations.copy { copy: CopySpec ->
                copy.from(dokkaHtmlDir)
                copy.into(apiDirectory.resolve("snapshot"))
            }
        } else {
            apiDirectory.resolve("index.html").writeText(apiIndexHtml(version))
            fileSystemOperations.copy { copy: CopySpec ->
                copy.from(dokkaHtmlDir)
                copy.into(apiDirectory.resolve("versions/$version"))
            }
        }
    }

    companion object {
        const val NAME: String = "buildSite"

        fun register(project: Project): TaskProvider<BuildSiteTask> =
            project.tasks.register(NAME, BuildSiteTask::class.java)
    }
}

private fun apiIndexHtml(version: String): String =
    """
    |<html xmlns="http://www.w3.org/1999/xhtml">
    |<head>
    |    <meta http-equiv="refresh" content="0;URL='versions/$version'" />
    |</head>
    |<body>
    |</body>
    |</html>
    """
        .trimMargin()
