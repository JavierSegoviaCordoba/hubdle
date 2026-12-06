package hubdle.declarative.config.documentation.site

import com.javiersc.kotlin.stdlib.endWithNewLine
import com.javiersc.kotlin.stdlib.removeDuplicateEmptyLines
import java.io.File
import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.file.CopySpec
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.FileSystemOperations
import org.gradle.api.file.ProjectLayout
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFiles
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Nested
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider

@CacheableTask
internal abstract class PreBuildSiteTask
@Inject
constructor(
    objects: ObjectFactory,
    layout: ProjectLayout,
    private val fileSystemOperations: FileSystemOperations,
) : DefaultTask() {

    init {
        group = "documentation"
        description = "Prepares the MkDocs sources of the site"
    }

    @get:Internal
    val rootDirectory: DirectoryProperty =
        objects.directoryProperty().convention(layout.projectDirectory)

    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    val sources: List<File>
        get() {
            val root: File = rootDirectory.get().asFile
            return listOf(root.resolve(README_FILE_NAME), root.resolve(CHANGELOG_FILE_NAME))
        }

    @get:Nested
    val projectsInfo: ListProperty<ProjectInfo> = objects.listProperty(ProjectInfo::class.java)

    @get:Input val qodana: Property<Boolean> = objects.property(Boolean::class.java)

    @get:Input
    @get:Optional
    val qodanaProjectKey: Property<String> = objects.property(String::class.java)

    @get:Input val sonar: Property<Boolean> = objects.property(Boolean::class.java)

    @get:Input
    @get:Optional
    val sonarProjectId: Property<String> = objects.property(String::class.java)

    @get:OutputDirectory
    val dotDocsDirectory: DirectoryProperty =
        objects.directoryProperty().convention(layout.projectDirectory.dir(DOT_DOCS))

    @get:OutputDirectory
    val buildDotDocsDirectory: DirectoryProperty =
        objects.directoryProperty().convention(layout.buildDirectory.dir(DOT_DOCS))

    @TaskAction
    fun run() {
        val root: File = rootDirectory.get().asFile
        val dotDocs: File = dotDocsDirectory.get().asFile
        val buildDotDocs: File = buildDotDocsDirectory.get().asFile
        writeDefaultDotDocs(dotDocs)
        buildBuildDotDocs(root, dotDocs, buildDotDocs)
        buildChangelogInDocs(root, buildDotDocs)
        buildApiInDocs(buildDotDocs)
        buildProjectsInDocs(buildDotDocs, projectsInfo.get())
        buildAnalysisInDocs(buildDotDocs)
        sanitizeMkDocsFile(buildDotDocs)
    }

    private fun writeDefaultDotDocs(dotDocs: File) {
        val mkDocsFile: File = dotDocs.resolve(MKDOCS_FILE_NAME)
        if (!mkDocsFile.exists()) {
            mkDocsFile.writeCreatingParents(DEFAULT_MKDOCS_YAML)
            dotDocs.resolve("docs/css/all.css").writeCreatingParents(DEFAULT_ALL_CSS)
            dotDocs.resolve("docs/assets/empty.file").writeCreatingParents("")
        }
    }

    private fun buildBuildDotDocs(root: File, dotDocs: File, buildDotDocs: File) {
        fileSystemOperations.copy { copy: CopySpec ->
            copy.from(dotDocs)
            copy.into(buildDotDocs)
        }
        val readme: File = root.resolve(README_FILE_NAME)
        if (!dotDocs.resolve("docs/index.md").exists() && readme.exists()) {
            buildDotDocs
                .resolve("docs/index.md")
                .writeCreatingParents(
                    readme.readLines().joinToString("\n") { line: String ->
                        line.replaceAssetsPath()
                    }
                )
        }
    }

    private fun buildChangelogInDocs(root: File, buildDotDocs: File) {
        val changelog: File = root.resolve(CHANGELOG_FILE_NAME)
        if (!changelog.exists()) return
        val docsChangelog: File = buildDotDocs.resolve("docs/$CHANGELOG_FILE_NAME")
        val content: List<String> = changelog.readLines()
        val firstVersionLine: Int =
            content.indexOfFirst { line: String ->
                line.contains("## [") && !line.contains("[Unreleased]")
            } - 1
        val updatedContent: List<String> =
            if (firstVersionLine > 0)
                content.subList(0, 1) + content.subList(firstVersionLine, content.size)
            else content
        docsChangelog.writeCreatingParents(updatedContent.joinToString("\n"))
        val mkDocsFile: File = buildDotDocs.resolve(MKDOCS_FILE_NAME)
        mkDocsFile.writeNavigation(mkDocsFile.docsNavigation.navs + "  - Changelog: CHANGELOG.md")
    }

    private fun buildApiInDocs(buildDotDocs: File) {
        val mkDocsFile: File = buildDotDocs.resolve(MKDOCS_FILE_NAME)
        val apiNavs: List<String> =
            listOf("  - API docs:", "    - Latest: api/", "    - Snapshot: api/snapshot/")
        mkDocsFile.writeNavigation(mkDocsFile.docsNavigation.navs + apiNavs)
    }

    private fun buildProjectsInDocs(buildDotDocs: File, projectsInfo: List<ProjectInfo>) {
        val projectsDirectory: File = buildDotDocs.resolve("docs/projects")
        projectsInfo.forEach { projectInfo: ProjectInfo ->
            val projectFile: File =
                projectsDirectory.resolve("${projectInfo.filePath}/${projectInfo.name}.md")
            projectFile.writeCreatingParents(
                projectInfo.mdFile.readLines().joinToString("\n") { line: String ->
                    line.replaceAssetsPath()
                }
            )
        }
        val navProjects: List<String> =
            buildMap<String, List<String>> {
                    projectsInfo.forEach { projectInfo: ProjectInfo ->
                        val fullPath: String =
                            "projects/${projectInfo.projectPath.drop(1).replace(":", "/")}"
                        val parentPath: String = fullPath.replaceAfterLast(projectInfo.name, "")
                        val projects: List<String> = this[parentPath].orEmpty()
                        val paths: List<String> = parentPath.split("/")
                        if (paths.isNotEmpty()) {
                            paths.reduce { previousPath: String, path: String ->
                                val accumulatedPath: String = "$previousPath/$path"
                                put(accumulatedPath, this[accumulatedPath].orEmpty())
                                accumulatedPath
                            }
                        }
                        put(parentPath, projects + projectInfo.name)
                    }
                }
                .flatMap { (path: String, projects: List<String>) ->
                    val count: Int = path.count { char: Char -> char == '/' } + 1
                    val indent: String = "  ".repeat(count)
                    buildList {
                        add("- ${path.split('/').last()}:".prependIndent(indent))
                        addAll(
                            projects.map { project: String ->
                                "- $project: $path/$project.md".prependIndent("$indent  ")
                            }
                        )
                    }
                }
                .cleanNavProjects()
        val mkDocsFile: File = buildDotDocs.resolve(MKDOCS_FILE_NAME)
        mkDocsFile.writeNavigation(mkDocsFile.docsNavigation.navs + "  - Projects:" + navProjects)
    }

    private fun buildAnalysisInDocs(buildDotDocs: File) {
        val qodana: Boolean = qodana.get()
        val sonar: Boolean = sonar.get()
        val newTab: String = "\" target=\"_blank"
        val navReports: List<String> = buildList {
            if (qodana || sonar) add("  - Analysis:")
            if (qodana) add("    - Qodana: $QODANA_PROJECTS_URL/${qodanaProjectKey.orNull}$newTab")
            if (sonar) add("    - Sonar: $SONAR_OVERVIEW_URL=${sonarProjectId.orNull}$newTab")
        }
        val mkDocsFile: File = buildDotDocs.resolve(MKDOCS_FILE_NAME)
        mkDocsFile.writeNavigation(mkDocsFile.docsNavigation.navs + navReports)
    }

    private fun sanitizeMkDocsFile(buildDotDocs: File) {
        val mkDocsFile: File = buildDotDocs.resolve(MKDOCS_FILE_NAME)
        mkDocsFile.writeText(mkDocsFile.readLines().removeDuplicateEmptyLines().endWithNewLine())
    }

    companion object {
        const val NAME: String = "preBuildSite"

        fun register(project: Project): TaskProvider<PreBuildSiteTask> =
            project.tasks.register(NAME, PreBuildSiteTask::class.java)
    }
}

internal data class DocsNavigation(val index: Int, val navs: Set<String>)

internal val File.docsNavigation: DocsNavigation
    get() {
        val content: List<String> = readLines()
        val navIndex: Int = content.indexOfFirst { line: String ->
            line.replace(" ", "").startsWith("nav:", true)
        }
        return DocsNavigation(
            index = navIndex,
            navs =
                content
                    .subList(navIndex + 1, content.size)
                    .takeWhile { line: String -> line.replace(" ", "").startsWith("-") }
                    .toSet(),
        )
    }

internal fun File.writeNavigation(newNavigations: Collection<String>) {
    val navigation: DocsNavigation = docsNavigation
    val content: List<String> = buildList {
        addAll(readLines())
        removeAt(navigation.index)
        removeAll(navigation.navs)
        add("")
        add("nav:")
        addAll(newNavigations)
        add("")
    }
    writeText(content.joinToString("\n"))
}

private fun File.writeCreatingParents(content: String) {
    parentFile.mkdirs()
    writeText(content)
}

private fun String.replaceAssetsPath(): String = replace(".docs/docs/assets", "assets")

private fun List<String>.cleanNavProjects(): List<String> {
    val lines: List<String> = this
    return buildList {
            if (lines.isNotEmpty()) {
                lines.reduce { previous: String, line: String ->
                    when {
                        previous == line -> {
                            removeLast()
                            add(line)
                            line
                        }
                        previous.isReference() && line.isReferenceOf(previous) -> {
                            add(previous.takeWhile(Char::isWhitespace) + line.trimIndent())
                            line
                        }
                        line.isReferenceOf(previous) && line.isReference() -> {
                            add(previous)
                            previous
                        }
                        else -> {
                            add(previous)
                            line
                        }
                    }
                }
            }
        }
        .distinctBy(String::trimIndent)
}

private fun String.isReference(): Boolean =
    filterNot(Char::isWhitespace).replaceBefore(":", "").drop(1).isEmpty()

private fun String.isReferenceOf(reference: String): Boolean =
    trimIndent().takeWhile { char: Char -> char != ':' } ==
        reference.trimIndent().takeWhile { char: Char -> char != ':' }

private const val QODANA_PROJECTS_URL: String = "https://qodana.cloud/projects"

private const val SONAR_OVERVIEW_URL: String = "https://sonarcloud.io/project/overview?id"

private const val DOT_DOCS: String = ".docs"

private const val MKDOCS_FILE_NAME: String = "mkdocs.yml"

private const val README_FILE_NAME: String = "README.md"

private const val CHANGELOG_FILE_NAME: String = "CHANGELOG.md"

private val DEFAULT_MKDOCS_YAML: String =
    """
    |# TODO: Change all necessary properties
    |site_name: NAME # TODO
    |site_description: DESCRIPTION # TODO
    |site_author: AUTHOR # TODO
    |remote_branch: gh-pages
    |
    |repo_name: REPO NAME # TODO
    |repo_url: https://github.com/USER/REPO-NAME # TODO
    |
    |copyright: 'Copyright &copy; 2021 AUTHOR' # TODO
    |
    |theme:
    |  name: 'material'
    |  language: 'en'
    |  # TODO favicon: 'assets/favicon.png'
    |  # TODO logo: 'assets/logo.svg'
    |  font:
    |    text: 'Fira Sans'
    |    code: 'JetBrains Mono'
    |  palette:
    |    - media: "(prefers-color-scheme: light)"
    |      scheme: default
    |      primary: 'white'
    |      accent: 'white'
    |      toggle:
    |        icon: material/weather-sunny
    |        name: Switch to dark mode
    |    - media: "(prefers-color-scheme: dark)"
    |      primary: 'indigo'
    |      accent: 'light blue'
    |      scheme: slate
    |      toggle:
    |        icon: material/weather-night
    |        name: Switch to light mode
    |
    |nav:
    |  - Overview: index.md
    |
    |plugins:
    |  - search
    |
    |markdown_extensions:
    |  - admonition
    |  - smarty
    |  - codehilite:
    |      guess_lang: false
    |      linenums: True
    |  - footnotes
    |  - meta
    |  - toc:
    |      permalink: true
    |  - pymdownx.betterem:
    |      smart_enable: all
    |  - pymdownx.caret
    |  - pymdownx.details
    |  - pymdownx.inlinehilite
    |  - pymdownx.magiclink
    |  - pymdownx.smartsymbols
    |  - pymdownx.superfences
    |  - tables
    |
    |extra:
    |  social:
    |    - icon: fontawesome/brands/github
    |      link: https://github.com/USER # TODO
    |    - icon: fontawesome/brands/twitter
    |      link: https://twitter.com/USER # TODO
    |
    |extra_css:
    |  - css/all.css
    |"""
        .trimMargin()

private val DEFAULT_ALL_CSS: String =
    """
    |code {
    |    font-weight: 600;
    |}
    |
    |@media screen and (min-width: 76.1875em) {
    |    .md-nav--primary .md-nav__title {
    |        display: none;
    |    }
    |}
    |
    |.md-nav__link--active {
    |    font-weight: bold;
    |}
    |"""
        .trimMargin()
