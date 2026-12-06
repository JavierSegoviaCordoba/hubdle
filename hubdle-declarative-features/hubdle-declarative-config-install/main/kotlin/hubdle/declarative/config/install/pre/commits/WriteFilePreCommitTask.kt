package hubdle.declarative.config.install.pre.commits

import java.io.File
import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.ProjectLayout
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.model.ObjectFactory
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault(because = "It appends the pre-commit hooks to the Git pre-commit file")
internal abstract class WriteFilePreCommitTask
@Inject
constructor(objects: ObjectFactory, layout: ProjectLayout) : DefaultTask() {

    init {
        group = INSTALL_GROUP
        description = "Writes the installed pre-commit hooks in the Git pre-commit file"
    }

    @get:Internal
    val preCommitsDirectory: DirectoryProperty =
        objects.directoryProperty().convention(layout.buildDirectory.dir(PRE_COMMITS_DIRECTORY))

    @get:Internal
    val gitPreCommitFile: RegularFileProperty =
        objects.fileProperty().convention(layout.projectDirectory.file(GIT_PRE_COMMIT_FILE))

    @TaskAction
    fun writeFile() {
        val preCommitsDir: File = preCommitsDirectory.get().asFile.apply(File::mkdirs)
        val preCommitFile: File = gitPreCommitFile.get().asFile
        preCommitFile.parentFile.mkdirs()
        preCommitFile.createNewFile()
        val currentText: String = preCommitFile.readText()
        val preCommitsText: String =
            preCommitsDir
                .listFiles()
                .orEmpty()
                .sortedBy(File::getName)
                .map(File::readText)
                .filterNot(currentText::contains)
                .joinToString("")
        if (currentText.lines().firstOrNull()?.contains(SHEBANG) == true) {
            preCommitFile.writeText(currentText + preCommitsText)
        } else {
            preCommitFile.writeText("$SHEBANG\n$currentText$preCommitsText")
        }
    }

    companion object {
        const val NAME: String = "writeFilePreCommit"

        fun register(project: Project): TaskProvider<WriteFilePreCommitTask> =
            project.tasks.register(NAME, WriteFilePreCommitTask::class.java)
    }
}

private const val GIT_PRE_COMMIT_FILE: String = ".git/hooks/pre-commit"

private const val SHEBANG: String = "#!/bin/bash"
