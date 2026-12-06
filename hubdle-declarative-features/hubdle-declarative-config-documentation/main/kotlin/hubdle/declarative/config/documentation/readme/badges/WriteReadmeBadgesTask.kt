package hubdle.declarative.config.documentation.readme.badges

import com.javiersc.kotlin.stdlib.removeDuplicateEmptyLines
import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.file.ProjectLayout
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider

@CacheableTask
internal abstract class WriteReadmeBadgesTask
@Inject
constructor(objects: ObjectFactory, layout: ProjectLayout) : DefaultTask() {

    init {
        group = "documentation"
        description = "Writes the badges at the top of the README"
    }

    @get:InputFile
    @get:PathSensitive(PathSensitivity.RELATIVE)
    val readmeFile: RegularFileProperty =
        objects.fileProperty().convention(layout.projectDirectory.file(README_FILE_NAME))

    @get:Input val projectGroup: Property<String> = objects.property(String::class.java)

    @get:Input val projectName: Property<String> = objects.property(String::class.java)

    @get:Input val repoUrl: Property<String> = objects.property(String::class.java)

    @get:Input val kotlinVersion: Property<String> = objects.property(String::class.java)

    @get:Input val kotlinBadge: Property<Boolean> = objects.property(Boolean::class.java)

    @get:Input val mavenCentralBadge: Property<Boolean> = objects.property(Boolean::class.java)

    @get:Input val snapshotsBadge: Property<Boolean> = objects.property(Boolean::class.java)

    @get:Input val buildBadge: Property<Boolean> = objects.property(Boolean::class.java)

    @get:Input val coverageBadge: Property<Boolean> = objects.property(Boolean::class.java)

    @get:Input val qualityBadge: Property<Boolean> = objects.property(Boolean::class.java)

    @get:Input val techDebtBadge: Property<Boolean> = objects.property(Boolean::class.java)

    @get:Input val projectKey: Property<String> = objects.property(String::class.java)

    @get:OutputFile
    val outputReadmeFile: RegularFileProperty =
        objects.fileProperty().convention(layout.projectDirectory.file(README_FILE_NAME))

    @TaskAction
    fun write() {
        val content: List<String> = readmeFile.get().asFile.readLines()
        val titleIndex: Int = content.indexOfFirst { line: String -> line.contains("# ") }
        val updatedContent: List<String> = buildList {
            addAll(readmeBadges())
            addAll(content.subList(titleIndex, content.lastIndex + 1))
            add("")
        }
        outputReadmeFile.get().asFile.writeText(updatedContent.joinToString(separator = "\n"))
    }

    private fun readmeBadges(): List<String> = buildList {
        if (kotlinBadge.get()) add(kotlinVersionBadge())
        if (mavenCentralBadge.get()) add(mavenRepoBadge(MavenRepo.MavenCentral))
        if (snapshotsBadge.get()) add(mavenRepoBadge(MavenRepo.Snapshot))
        add("")
        if (buildBadge.get()) add(buildBadge())
        if (coverageBadge.get()) add(analysisBadge(Sonar.Coverage))
        if (qualityBadge.get()) add(analysisBadge(Sonar.Quality))
        if (techDebtBadge.get()) add(analysisBadge(Sonar.TechDebt))
        add("")
    }
        .removeDuplicateEmptyLines()
        .lines()
        .dropWhile(String::isBlank)
        .let { lines: List<String> -> if (lines.any(String::isNotBlank)) lines else emptyList() }

    private fun kotlinVersionBadge(): String {
        logger.lifecycle("Kotlin version: ${kotlinVersion.get()}")
        return "![Kotlin version]" +
            "($SHIELDS_IO_URL/badge/kotlin-${kotlinVersion.get()}-blueviolet" +
            "?logo=kotlin&logoColor=white)"
    }

    private fun mavenRepoBadge(mavenRepo: MavenRepo): String {
        val label: String = mavenRepo.name
        val labelPath: String = label.replace(" ", "%20")
        val group: String = projectGroup.get()
        val groupPath: String = group.replace(".", "/")
        val namePath: String = projectName.get()
        return if (mavenRepo == MavenRepo.Snapshot) {
            "[![$label]" +
                "($SHIELDS_IO_URL/nexus/s/$group/$namePath" +
                "?server=https%3A%2F%2Foss.sonatype.org%2F" +
                "&label=$labelPath)]" +
                "(https://oss.sonatype.org/content/repositories/snapshots/$groupPath/$namePath/)"
        } else {
            "[![$label]" +
                "($SHIELDS_IO_URL/maven-central/v/$group/$namePath" +
                "?label=$labelPath)]" +
                "(https://repo1.maven.org/maven2/$groupPath/$namePath/)"
        }
    }

    private fun buildBadge(): String {
        val repo: String = repoUrl.get().replace("https://github.com/", "")
        return "[![Build]" +
            "($SHIELDS_IO_URL/github/actions/workflow/status/$repo/build-kotlin.yaml" +
            "?label=Build&logo=GitHub)]" +
            "(${repoUrl.get()}/tree/main)"
    }

    private fun analysisBadge(sonar: Sonar): String =
        "[![${sonar.label}]" +
            "($SHIELDS_IO_URL/sonar/${sonar.path}/${projectKey.get()}" +
            "?label=${sonar.label.replace(" ", "%20")}&logo=SonarCloud" +
            "&logoColor=white&server=https%3A%2F%2Fsonarcloud.io)]" +
            "(https://sonarcloud.io/dashboard?id=${projectKey.get()})"

    companion object {
        const val NAME: String = "writeReadmeBadges"

        fun register(project: Project): TaskProvider<WriteReadmeBadgesTask> =
            project.tasks.register(NAME, WriteReadmeBadgesTask::class.java)
    }
}

private const val README_FILE_NAME: String = "README.md"

private const val SHIELDS_IO_URL: String = "https://img.shields.io"

private enum class MavenRepo {
    MavenCentral,
    Snapshot,
}

private enum class Sonar(val label: String, val path: String) {
    Coverage("Coverage", "coverage"),
    Quality("Quality", "quality_gate"),
    TechDebt("Tech debt", "tech_debt"),
}
