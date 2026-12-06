package hubdle.declarative.config.format

import com.diffplug.gradle.spotless.KotlinExtension
import com.diffplug.gradle.spotless.SpotlessExtension
import com.diffplug.spotless.kotlin.KtfmtStep
import com.diffplug.spotless.kotlin.KtfmtStep.KtfmtFormattingOptions
import com.diffplug.spotless.kotlin.KtfmtStep.TrailingCommaManagementStrategy.ONLY_ADD
import hubdle.declarative.config.format.dsl.HubdleConfigFormat
import hubdle.platform.logLifecycle
import java.io.File
import java.util.concurrent.Callable
import org.gradle.api.Project
import org.gradle.api.file.FileCollection
import org.gradle.api.file.SourceDirectorySet
import org.gradle.api.tasks.util.PatternFilterable
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal class HubdleConfigFormatReaction : Reaction<HubdleConfigFormat, Project> {

    override fun on(data: HubdleConfigFormat, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureFormat(data)
        }
    }

    private fun Project.configureFormat(data: HubdleConfigFormat) {
        pluginManager.apply(SPOTLESS_PLUGIN_ID)
        val ktfmtVersion: String = data.ktfmtVersion().orNull ?: KtfmtStep.defaultVersion()
        logLifecycle(data, NAME) { "Project '$path' formats Kotlin with ktfmt '$ktfmtVersion'" }
        extensions.configure(SpotlessExtension::class.java) { spotless: SpotlessExtension ->
            spotless.kotlin { kotlin: KotlinExtension ->
                kotlin.target(kotlinFiles { includes(data) })
                kotlin.targetExclude(kotlinFiles { excludes(data) })
                kotlin.ktfmt(ktfmtVersion).kotlinlangStyle().configure {
                    options: KtfmtFormattingOptions ->
                    options.setRemoveUnusedImports(true)
                    options.setTrailingCommaManagementStrategy(ONLY_ADD)
                }
            }
        }
        FormatTasks.register(this)
    }

    private fun Project.kotlinFiles(patterns: () -> List<String>): FileCollection =
        files(
            Callable {
                val includes: List<String> = patterns()
                if (includes.isEmpty()) emptyList<File>()
                else
                    fileTree(projectDir).matching { filterable: PatternFilterable ->
                        filterable.include(includes)
                    }
            }
        )

    private fun Project.includes(data: HubdleConfigFormat): List<String> =
        kotlinSourceDirectoriesPatterns(KotlinSourceSet::kotlin) + data.includes().orNull.orEmpty()

    private fun Project.excludes(data: HubdleConfigFormat): List<String> {
        val buildDirName: String = layout.buildDirectory.asFile.get().name
        val specialDirsPatterns: List<String> =
            listOf("$buildDirName/**/*.kt", "$buildDirName/*.kt", ".gradle/**/*.kt", ".gradle/*.kt")
        return specialDirsPatterns +
            kotlinSourceDirectoriesPatterns(KotlinSourceSet::resources) +
            data.excludes().orNull.orEmpty()
    }

    private fun Project.kotlinSourceDirectoriesPatterns(
        directories: (KotlinSourceSet) -> SourceDirectorySet
    ): List<String> {
        val buildDirName: String = layout.buildDirectory.asFile.get().name
        val sourceSets: List<KotlinSourceSet> =
            extensions
                .findByType(KotlinProjectExtension::class.java)
                ?.sourceSets
                ?.toList()
                .orEmpty()
        return sourceSets
            .flatMap { sourceSet: KotlinSourceSet -> directories(sourceSet).srcDirs }
            .map { directory: File -> directory.relativeTo(projectDir).invariantSeparatorsPath }
            .filterNot { path: String -> path.startsWith(buildDirName) }
            .flatMap { path: String -> listOf("$path/**/*.kt", "$path/*.kt") }
    }

    companion object {
        const val NAME: String = "format"
        const val PATH: String = "hubdle.config.format"
        private const val SPOTLESS_PLUGIN_ID: String = "com.diffplug.spotless"
    }
}
