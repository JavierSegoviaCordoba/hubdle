package hubdle.declarative.kotlin.compiler.devkit

import java.io.File
import org.gradle.api.Project
import org.gradle.api.file.Directory
import org.gradle.api.file.SourceDirectorySet
import org.gradle.api.provider.Provider
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal fun Project.configureDevKitSourceSets(
    kotlin: KotlinProjectExtension,
    log: (String) -> Unit,
) {
    kotlin.sourceSets.configureEach { sourceSet: KotlinSourceSet ->
        val directory: String = devKitSourceSetDirectory(sourceSet.name) ?: return@configureEach
        log("Project '$path' maps the source set '${sourceSet.name}' to '$directory'")
        sourceSet.kotlin.setSrcDirs(sourceDirectories(directory, KOTLIN))
        if (sourceSet.isDevKitTest) {
            sourceSet.resources.setSrcDirs(listOf(layout.projectDirectory.dir("$directory/$DATA")))
        } else {
            sourceSet.resources.setSrcDirs(sourceDirectories(directory, RESOURCES))
        }
    }
    afterEvaluate { evaluated: Project ->
        kotlin.sourceSets
            .matching { sourceSet: KotlinSourceSet ->
                DEVKIT_LEAF_GENERATE_TESTS_REGEX.matches(sourceSet.name)
            }
            .forEach { sourceSet: KotlinSourceSet ->
                sourceSet.kotlin.remapDevKitDefaultDirectories(evaluated)
                sourceSet.resources.remapDevKitDefaultDirectories(evaluated)
            }
    }
}

internal fun Project.devKitTestDataDirectories(
    kotlin: KotlinProjectExtension
): Provider<List<File>> = provider {
    kotlin.sourceSets
        .filter { sourceSet: KotlinSourceSet ->
            sourceSet.isDevKitTest && devKitSourceSetDirectory(sourceSet.name) != null
        }
        .flatMap { sourceSet: KotlinSourceSet -> sourceSet.resources.srcDirs }
}

internal fun devKitSourceSetDirectory(name: String): String? =
    when {
        name == DEVKIT_ENTRY_POINT -> null
        DEVKIT_LEAF_REGEX.matches(name) -> null
        name == DEVKIT_GENERATE_TESTS -> "common/$DEVKIT_GENERATE_TESTS"
        name.startsWith(DEVKIT_GENERATE_TESTS) -> {
            val group: String = name.removePrefix(DEVKIT_GENERATE_TESTS).decapitalize()
            "$group/$DEVKIT_GENERATE_TESTS"
        }
        else -> {
            val compilation: String? = DEVKIT_COMPILATION_SUFFIXES.firstOrNull { suffix: String ->
                name.endsWith(suffix) && name != suffix
            }
            if (compilation != null) {
                "${name.removeSuffix(compilation)}/${compilation.decapitalize()}"
            } else {
                name
            }
        }
    }

private fun Project.sourceDirectories(directory: String, type: String): List<Provider<Directory>> =
    listOf(
        provider { layout.projectDirectory.dir("$directory/$type") },
        layout.buildDirectory.dir("$GENERATED/$directory/$type"),
    )

private val KotlinSourceSet.isDevKitTest: Boolean
    get() = name.endsWith(TEST)

private fun SourceDirectorySet.remapDevKitDefaultDirectories(project: Project) {
    val sourceDirectory: File = project.projectDir.resolve(SRC)
    val remapped: List<File> = srcDirs.map { directory: File ->
        if (!directory.startsWith(sourceDirectory)) return@map directory
        val relativePath: String = directory.relativeTo(sourceDirectory).invariantSeparatorsPath
        val sourceSetName: String = relativePath.substringBefore('/')
        val kind: String = relativePath.substringAfter('/', missingDelimiterValue = "")
        val hubdleDirectory: String =
            devKitSourceSetDirectory(sourceSetName) ?: return@map directory
        project.projectDir.resolve("$hubdleDirectory/$kind")
    }
    setSrcDirs(remapped)
}

private fun String.decapitalize(): String = replaceFirstChar(Char::lowercaseChar)

private const val DATA: String = "data"
private const val DEVKIT_ENTRY_POINT: String = "entryPoint"
private const val DEVKIT_GENERATE_TESTS: String = "generateTests"
private const val GENERATED: String = "generated"
private const val KOTLIN: String = "kotlin"
private const val RESOURCES: String = "resources"
private const val SRC: String = "src"
private const val TEST: String = "Test"

private val DEVKIT_COMPILATION_SUFFIXES: List<String> = listOf("TestFixtures", "Test", "Main")

private const val DEVKIT_TARGET_PATTERN: String = """k\d[0-9a-z_]*"""

private val DEVKIT_LEAF_REGEX: Regex =
    Regex("""^$DEVKIT_TARGET_PATTERN(Main|TestFixtures|Test|GenerateTests)$""")

private val DEVKIT_LEAF_GENERATE_TESTS_REGEX: Regex =
    Regex("""^${DEVKIT_TARGET_PATTERN}GenerateTests$""")
