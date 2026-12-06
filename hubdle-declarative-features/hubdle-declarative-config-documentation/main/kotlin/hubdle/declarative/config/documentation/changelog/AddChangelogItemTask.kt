package hubdle.declarative.config.documentation.changelog

import java.io.File
import javax.inject.Inject
import org.eclipse.jgit.api.Git
import org.eclipse.jgit.lib.Constants
import org.eclipse.jgit.lib.Repository
import org.eclipse.jgit.revwalk.RevCommit
import org.eclipse.jgit.storage.file.FileRepositoryBuilder
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.ProjectLayout
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.tasks.options.Option

@CacheableTask
internal abstract class AddChangelogItemTask
@Inject
constructor(objects: ObjectFactory, layout: ProjectLayout) : DefaultTask() {

    init {
        group = CHANGELOG_GROUP
        description = "Adds an item to the unreleased version of the changelog"
    }

    @get:Input
    @get:Optional
    @get:Option(option = "added", description = "Add an item to the `added` section")
    val added: Property<String> = objects.property(String::class.java)

    @get:Input
    @get:Optional
    @get:Option(option = "changed", description = "Add an item to the `changed` section")
    val changed: Property<String> = objects.property(String::class.java)

    @get:Input
    @get:Optional
    @get:Option(option = "deprecated", description = "Add an item to the `deprecated` section")
    val deprecated: Property<String> = objects.property(String::class.java)

    @get:Input
    @get:Optional
    @get:Option(option = "removed", description = "Add an item to the `removed` section")
    val removed: Property<String> = objects.property(String::class.java)

    @get:Input
    @get:Optional
    @get:Option(option = "fixed", description = "Add an item to the `fixed` section")
    val fixed: Property<String> = objects.property(String::class.java)

    @get:Input
    @get:Optional
    @get:Option(option = "updated", description = "Add an item to the `updated` section")
    val updated: Property<String> = objects.property(String::class.java)

    @get:Input
    @get:Optional
    @get:Option(
        option = "renovate",
        description = "Extract dependencies from the table in the PR body",
    )
    val renovate: Property<String> = objects.property(String::class.java)

    @get:Input
    @get:Optional
    @get:Option(
        option = "renovatePath",
        description = "Extract dependencies from the table in the PR body from a file",
    )
    val renovatePath: Property<String> = objects.property(String::class.java)

    @get:Input
    @get:Option(
        option = "renovateCommitTable",
        description = "Extract dependencies from the table in the commit body",
    )
    val renovateCommitTable: Property<Boolean> =
        objects.property(Boolean::class.java).convention(false)

    @get:Internal val rootDirectory: DirectoryProperty = objects.directoryProperty()

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    val changelogFileInput: RegularFileProperty =
        objects.fileProperty().convention(layout.projectDirectory.file(CHANGELOG_FILE_NAME))

    @get:OutputFile
    val changelogFileOutput: RegularFileProperty =
        objects.fileProperty().convention(layout.projectDirectory.file(CHANGELOG_FILE_NAME))

    @TaskAction
    fun run() {
        check(changelogFileInput.get().asFile.exists()) { "CHANGELOG.md file doesn't found" }
        addItem(ADDED, added.orNull)
        addItem(CHANGED, changed.orNull)
        addItem(DEPRECATED, deprecated.orNull)
        addItem(REMOVED, removed.orNull)
        addItem(FIXED, fixed.orNull)
        addItem(UPDATED, updated.orNull)
        addRenovateItems()
    }

    private fun addItem(header: String, item: String?) {
        if (!item.isNullOrEmpty()) writeChanges(header, listOf(item))
    }

    private fun addRenovateItems() {
        val rootDir: File = rootDirectory.get().asFile
        val dependenciesFromPullRequest: List<String> =
            dependenciesFromRenovatePullRequestBody(rootDir, renovate.orNull, renovatePath.orNull)
        val dependenciesFromCommit: List<String> =
            if (renovateCommitTable.get()) dependenciesFromRenovateCommit(rootDir) else emptyList()
        val dependencies: List<String> = dependenciesFromPullRequest.ifEmpty {
            dependenciesFromCommit
        }
        if (dependencies.isNotEmpty()) {
            logger.lifecycle(UPDATED)
            for (dependency: String in dependencies) {
                logger.lifecycle("- $dependency")
            }
            writeChanges(UPDATED, dependencies)
        }
    }

    private fun writeChanges(header: String, changes: List<String>) {
        val changelog: Changelog =
            changelogFileInput.get().asFile.readText().addChanges(header, changes)
        changelogFileOutput.get().asFile.writeText("$changelog")
    }

    companion object {
        const val NAME: String = "addChangelogItem"

        fun register(project: Project): TaskProvider<AddChangelogItemTask> =
            project.tasks.register(NAME, AddChangelogItemTask::class.java) {
                task: AddChangelogItemTask ->
                task.rootDirectory.convention(project.layout.settingsDirectory)
            }
    }
}

private const val ADDED: String = "### Added"
private const val CHANGED: String = "### Changed"
private const val DEPRECATED: String = "### Deprecated"
private const val REMOVED: String = "### Removed"
private const val FIXED: String = "### Fixed"
private const val UPDATED: String = "### Updated"

private val UPDATE_REGEX: Regex = Regex("""(- `)(.*)( )(->)( )(.*)(`)""")

private fun String.addChanges(header: String, changes: List<String>): Changelog {
    val lines: List<String> = lines()
    val lastUnreleasedLineIndex: Int =
        lines
            .indexOfFirst { line: String -> line.isHeader && !line.isUnreleased }
            .takeIf { index: Int -> index != -1 } ?: lines.lastIndex
    val unreleasedLines: List<String> = lines.subList(0, lastUnreleasedLineIndex)
    val updatedLines: MutableList<String> = mutableListOf()
    var shouldAddChanges: Boolean = true
    for (line: String in lines) {
        updatedLines.add(line)
        if (line.startsWith(header) && shouldAddChanges) {
            shouldAddChanges = false
            for (change: String in changes) {
                val isAlreadyAdded: Boolean = unreleasedLines.any { unreleasedLine: String ->
                    unreleasedLine.contains(change)
                }
                if (!isAlreadyAdded) updatedLines.add("- $change")
            }
        }
    }
    runCatching { updatedLines.removePreviousUpdates(lastUnreleasedLineIndex) }
    return Changelog.fromString(updatedLines.joinToString("\n"))
}

private fun MutableList<String>.removePreviousUpdates(lastUnreleasedLineIndex: Int) {
    forEachIndexed { index: Int, line: String ->
        if (UPDATE_REGEX.matches(line)) {
            for (otherIndex: Int in index + 1 until lastUnreleasedLineIndex) {
                val otherLine: String = this[otherIndex]
                if (otherLine.module == line.module && UPDATE_REGEX.matches(otherLine)) {
                    removeAt(otherIndex)
                }
            }
        }
    }
}

private fun dependenciesFromRenovatePullRequestBody(
    rootDir: File,
    body: String?,
    path: String?,
): List<String> {
    val renovateLines: List<String> =
        when {
            !body.isNullOrBlank() -> body.split("""\n""")
            !path.isNullOrBlank() -> rootDir.resolve(path).readText().split("\n")
            else -> emptyList()
        }
    return renovateLines
        .asSequence()
        .filter(String::isNotBlank)
        .map { line: String -> line.replace("""\n""", "\n") }
        .dropWhile { line: String -> !line.startsWith("| Package | Change |") }
        .dropWhile { line: String -> !line.startsWith("|---") }
        .drop(1)
        .takeWhile { line: String -> line.startsWith("| ") }
        .flatMap { line: String -> line.split("|") }
        .map { cell: String -> cell.replace(" ", "") }
        .map { cell: String ->
            if (!cell.startsWith("`")) cell else cell.replace("`", "").split("->")[1]
        }
        .filter(String::isNotBlank)
        .filterNot { cell: String -> cell.startsWith("[!") }
        .map { cell: String ->
            if (cell.startsWith("[")) cell.drop(1).takeWhile { char: Char -> char != ']' } else cell
        }
        .zipWithNext { name: String, version: String ->
            val isName: Boolean = name.first().let { char: Char -> char.isLetter() || char == '[' }
            if (isName) "`$name -> $version`" else null
        }
        .filterNotNull()
        .toList()
}

private fun dependenciesFromRenovateCommit(rootDir: File): List<String> {
    val gitDir: File = rootDir.walkTopDown().first { file: File -> file.name == ".git" }
    val repository: Repository =
        FileRepositoryBuilder().setGitDir(gitDir).readEnvironment().findGitDir().build()
    val commits: List<RevCommit> =
        Git(repository).log().add(repository.resolve(Constants.HEAD)).call().toList()
    val latestCommit: RevCommit = commits.first { commit: RevCommit ->
        RENOVATE_COMMIT_KEYWORDS.all { keyword: String -> keyword in commit.fullMessage }
    }
    return latestCommit.fullMessage
        .lines()
        .dropWhile { line: String -> !line.startsWith("| ----") }
        .drop(1)
        .dropLastWhile { line: String -> !line.startsWith("|") && !line.endsWith("|") }
        .map { line: String ->
            val cells: List<String> =
                line.filterNot(Char::isWhitespace).split("|").drop(2).dropLast(1)
            "`${cells.first()} -> ${cells.last()}`"
        }
        .distinct()
}

private val RENOVATE_COMMIT_KEYWORDS: List<String> = listOf("datasource", "package", "from", "to")

private val String.module: String
    get() =
        filterNot(Char::isWhitespace)
            .replace("`", "")
            .replaceAfter("->", "")
            .replace("->", "")
            .drop(1)

private val String.isHeader: Boolean
    get() = startsWith("## [") || startsWith("## ")

private val String.isUnreleased: Boolean
    get() = contains("## [Unreleased]", true) || contains("## Unreleased", true)
