package hubdle.declarative.kotlin.compiler.devkit

import java.io.File
import javax.inject.Inject
import kotlin.io.path.deleteExisting
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.model.ObjectFactory
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault(because = "It deletes files")
public abstract class DeleteCompilerTextTestFiles @Inject constructor(objects: ObjectFactory) :
    DefaultTask() {

    @get:Internal
    public val testDataDirectories: ConfigurableFileCollection = objects.fileCollection()

    init {
        group = "verification"
        description = "Deletes the dumps of the compiler tests"
    }

    @TaskAction
    public fun deleteFiles() {
        val dumps: List<File> =
            testDataDirectories.files
                .asSequence()
                .filter(File::isDirectory)
                .flatMap { directory: File -> directory.dumps() }
                .toList()
        for (dump: File in dumps) dump.toPath().deleteExisting()
    }

    public companion object {
        public const val NAME: String = "deleteCompilerTextTestFiles"

        public fun register(project: Project): TaskProvider<DeleteCompilerTextTestFiles> =
            project.tasks.register(NAME, DeleteCompilerTextTestFiles::class.java)
    }
}

private fun File.dumps(): Sequence<File> =
    walkTopDown()
        .filter(File::isFile)
        .filter { file: File -> file.extension in DUMP_EXTENSIONS }
        .filter { dump: File ->
            val path: String = dump.relativeTo(this).path
            !path.contains("TODO", ignoreCase = true) &&
                !path.contains("DISABLED", ignoreCase = true)
        }

private val DUMP_EXTENSIONS: Set<String> = setOf("txt", "patch")
