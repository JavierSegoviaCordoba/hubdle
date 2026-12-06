package hubdle.declarative.settings.autoinclude

import java.io.File

private val BUILD_FILE_NAMES: Set<String> =
    setOf("build.gradle.xdl", "build.gradle.kts", "build.gradle")

private val SETTINGS_FILE_NAMES: Set<String> =
    setOf("settings.gradle.xdl", "settings.gradle.kts", "settings.gradle")

private const val BUILD_SRC: String = "buildSrc"
private const val BUILD_DIRECTORY_PREFIX: String = "build"
private const val GRADLE_DIRECTORY: String = "gradle"
private const val HIDDEN_PREFIX: String = "."

internal fun File.findBuildDirectories(): List<File> =
    listFiles().orEmpty().filter(File::isDirectory).sortedBy(File::getName).flatMap {
        directory: File ->
        when {
            directory.name == BUILD_SRC -> emptyList()
            directory.isProject || directory.isBuild -> listOf(directory)
            directory.isSpecialDirectory -> emptyList()
            else -> directory.findBuildDirectories()
        }
    }

internal fun List<File>.projects(root: File): List<String> = filter { directory: File ->
    directory.isProject
}
    .map { directory: File -> directory.relativeTo(root).path }

internal fun List<File>.builds(root: File): List<String> = filter { directory: File ->
    directory.isBuild
}
    .map { directory: File -> directory.relativeTo(root).path }

internal fun String.toProjectPath(): String {
    val path: String = replace(File.separatorChar, ':').replace('/', ':').replace('\\', ':')
    return if (path.startsWith(":")) path else ":$path"
}

internal fun String.toIncludedBuildPath(): String =
    replace(File.separatorChar, '/').replace(':', '/').replace('\\', '/').trimStart('/')

private val File.isSpecialDirectory: Boolean
    get() =
        name.startsWith(HIDDEN_PREFIX) ||
            name.startsWith(BUILD_DIRECTORY_PREFIX) ||
            name == GRADLE_DIRECTORY

private val File.isProject: Boolean
    get() = isDirectory && !isBuild && hasAny(BUILD_FILE_NAMES)

private val File.isBuild: Boolean
    get() = isDirectory && hasAny(SETTINGS_FILE_NAMES)

private fun File.hasAny(names: Set<String>): Boolean = names.any { name: String ->
    resolve(name).isFile
}
