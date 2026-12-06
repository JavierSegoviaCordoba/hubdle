package hubdle.declarative.config.documentation.site

import java.io.File
import org.gradle.api.Project
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity

internal data class ProjectInfo(
    @get:Input val name: String,
    @get:Input val projectPath: String,
    @get:InputFile @get:PathSensitive(PathSensitivity.RELATIVE) val mdFile: File,
) {

    @get:Input
    val filePath: String
        get() = projectPath.split(':').filter(String::isNotEmpty).joinToString("/")
}

internal val Project.projectsInfo: List<ProjectInfo>
    get() =
        subprojects.sortedBy(Project::getPath).mapNotNull { project: Project ->
            val mdFiles: List<File> =
                project.projectDir
                    .walkTopDown()
                    .maxDepth(1)
                    .filter { file: File -> file.isFile && file.name.endsWith(".md", true) }
                    .toList()
            val mdFile: File? =
                mdFiles.find { file: File -> file.name.contains("MODULE", true) }
                    ?: mdFiles.find { file: File -> file.name.contains("README", true) }
                    ?: mdFiles.firstOrNull()
            if (mdFile != null) {
                ProjectInfo(project.name, project.path, mdFile)
            } else {
                logger.lifecycle(
                    "${project.name} hasn't a markdown file, so it won't be added to docs"
                )
                null
            }
        }
