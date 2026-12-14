package com.javiersc.hubdle.project.tasks._internal.lifecycle

import com.android.build.api.dsl.AndroidSourceSet
import com.javiersc.gradle.properties.extensions.getBooleanProperty
import com.javiersc.hubdle.project.extensions._internal.sourceSetsDirs
import com.javiersc.hubdle.project.extensions.config.binary.compatibility.validator.hubdleBinaryCompatibilityValidator
import com.javiersc.hubdle.project.tasks.HubdleTask
import java.io.File
import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.ProjectLayout
import org.gradle.api.model.ObjectFactory
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.findByType
import org.gradle.kotlin.dsl.property
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.setProperty
import org.gradle.language.base.plugins.LifecycleBasePlugin.CHECK_TASK_NAME
import org.gradle.language.base.plugins.LifecycleBasePlugin.VERIFICATION_GROUP
import org.gradle.work.DisableCachingByDefault
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

/**
 * Checks the Hubdle conventions that stop working without any error, for example, the sources of a
 * directory that is not in any source set, which are not compiled or tested, or the ABI dumps of a
 * project without the binary compatibility validator, which are not checked.
 *
 * It is registered only if the `hubdle.check.conventions` Gradle property is `true`, and the
 * `check` and `tests` tasks depend on it.
 */
@DisableCachingByDefault(because = "It only reads the project directory")
public abstract class CheckConventionsTask
@Inject
constructor(objects: ObjectFactory, layout: ProjectLayout) : DefaultTask(), HubdleTask {

    init {
        group = VERIFICATION_GROUP
        description = "Checks the Hubdle conventions that stop working without any error"
    }

    @get:Internal
    public val projectDirectory: DirectoryProperty =
        objects.directoryProperty().convention(layout.projectDirectory)

    @get:Input public val sourceDirectories: SetProperty<String> = objects.setProperty<String>()

    @get:Input
    public val binaryCompatibilityValidatorEnabled: Property<Boolean> =
        objects.property<Boolean>().convention(false)

    @TaskAction
    public fun checkConventions() {
        val violations: String? =
            conventionViolations(
                projectDir = projectDirectory.get().asFile,
                sourceDirs = sourceDirectories.get().map(::File),
                binaryCompatibilityValidatorEnabled = binaryCompatibilityValidatorEnabled.get(),
            )
        if (violations != null) throw GradleException(violations)
    }

    public companion object {

        public const val NAME: String = "checkConventions"

        public const val PROPERTY: String = "hubdle.check.conventions"

        public fun register(project: Project) {
            if (!project.getBooleanProperty(PROPERTY).orElse(false).get()) return

            val checkConventions: TaskProvider<CheckConventionsTask> =
                project.tasks.register<CheckConventionsTask>(NAME) {
                    sourceDirectories.set(project.sourceDirectories())
                    binaryCompatibilityValidatorEnabled.set(
                        project.hubdleBinaryCompatibilityValidator.isFullEnabled
                    )
                }

            project.tasks
                .named { name: String -> name == CHECK_TASK_NAME || name == TestsTask.NAME }
                .configureEach { task: Task -> task.dependsOn(checkConventions) }
        }
    }
}

/**
 * The message with the Hubdle conventions that [projectDir] breaks, or `null` if there are none:
 * - the source directories that are not in [sourceDirs], the directories of its source sets;
 * - the ABI dumps, if the binary compatibility validator is not enabled.
 */
internal fun conventionViolations(
    projectDir: File,
    sourceDirs: List<File>,
    binaryCompatibilityValidatorEnabled: Boolean,
): String? {
    val unusedSourceDirs: List<String> =
        projectDir
            .sourceDirectoryCandidates()
            .filter { dir: File ->
                sourceDirs.none { sourceDir: File -> dir.startsWith(sourceDir) }
            }
            .map { dir: File -> dir.relativeTo(projectDir).invariantSeparatorsPath }
            .sorted()

    val uncheckedAbiDumps: List<String> =
        if (binaryCompatibilityValidatorEnabled) emptyList()
        else
            projectDir.abiDumps().map { dump: File ->
                dump.relativeTo(projectDir).invariantSeparatorsPath
            }

    val messages: List<String> =
        listOfNotNull(
            unusedSourceDirs.ifEmpty { null }?.let(::unusedSourceDirectoriesMessage),
            uncheckedAbiDumps.ifEmpty { null }?.let(::uncheckedAbiDumpsMessage),
        )
    return messages.ifEmpty { null }?.joinToString("\n\n")
}

private fun Project.sourceDirectories(): Provider<Set<String>> = provider {
    val javaSourceDirs: List<File> =
        extensions.findByType<JavaPluginExtension>()?.sourceSets.orEmpty().flatMap { set: SourceSet
            ->
            set.allSource.srcDirs
        }
    val kotlinSourceDirs: Set<File> =
        sourceSetsDirs(
            kotlin = { set: KotlinSourceSet -> set.kotlin.srcDirs + set.resources.srcDirs },
            android = { set: AndroidSourceSet -> listOf(set.java, set.kotlin, set.resources) },
        )
    (javaSourceDirs + kotlinSourceDirs).map(File::getPath).toSet()
}

/**
 * The `kotlin` and `java` directories with files in the directories of the source sets, as
 * `main/kotlin`, or of the Kotlin Multiplatform source sets, as `jvm/main/kotlin`. The build
 * directory, the hidden directories and the ones of other projects or builds are skipped.
 */
private fun File.sourceDirectoryCandidates(): List<File> =
    sourceSetDirectories()
        .flatMap { dir: File ->
            listOf(dir) + dir.sourceSetDirectories()
        }
        .flatMap { dir: File -> SourceDirectoryNames.map(dir::resolve) }
        .filter { dir: File -> dir.walk().any(File::isFile) }

private fun File.sourceSetDirectories(): List<File> =
    listFiles()
        .orEmpty()
        .filter { dir: File -> dir.isDirectory }
        .filterNot { dir: File -> dir.name == "build" || dir.name.startsWith(".") }
        .filterNot { dir: File -> BuildFileNames.any { name: String -> dir.resolve(name).isFile } }

/** The ABI dumps of the binary compatibility validator, as `api/library.api`. */
private fun File.abiDumps(): List<File> =
    resolve("api")
        .walk()
        .filter { file: File -> file.isFile && file.extension == "api" }
        .sorted()
        .toList()

private val SourceDirectoryNames: List<String> = listOf("kotlin", "java")

private val BuildFileNames: List<String> =
    listOf(
        "build.gradle",
        "build.gradle.kts",
        "build.gradle.dcl",
        "settings.gradle",
        "settings.gradle.kts",
        "settings.gradle.dcl",
    )

private val RenamedSourceSets: Map<String, String> =
    mapOf("testFunctional" to "functionalTest", "testIntegration" to "integrationTest")

private fun unusedSourceDirectoriesMessage(unusedSourceDirs: List<String>): String = buildString {
    appendLine("These directories are not in any source set, so their sources are not compiled:")
    for (dir in unusedSourceDirs) {
        val sourceSet: String = dir.substringBeforeLast("/").substringAfterLast("/")
        val renamed: String? = RenamedSourceSets[sourceSet]
        append("  - $dir")
        if (renamed != null) append(" (the `$sourceSet` source set is `$renamed` now)")
        appendLine()
    }
    append("Move them to the directory of a source set, or add them to one.")
}

private fun uncheckedAbiDumpsMessage(dumps: List<String>): String = buildString {
    appendLine(
        "These ABI dumps are not checked, the binary compatibility validator is not enabled:"
    )
    for (dump in dumps) appendLine("  - $dump")
    append("Enable it with `hubdle { config { binaryCompatibilityValidator() } }` in this project.")
}
