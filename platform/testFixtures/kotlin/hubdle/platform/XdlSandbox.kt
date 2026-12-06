package hubdle.platform

import java.io.File
import java.net.URL
import java.nio.file.Files
import java.nio.file.Path
import org.gradle.util.GradleVersion

private const val MAVEN_LOCAL_TEST: String = "MAVEN_LOCAL_TEST"
private const val HUBDLE_VERSION: String = "HUBDLE_VERSION"
private const val PLUGIN_UNDER_TEST_REPO: String = "com.autonomousapps.plugin-under-test.repo"
private const val PLUGIN_UNDER_TEST_VERSION: String = "com.autonomousapps.plugin-under-test.version"
private const val XDL_GRADLE_VERSION: String = "hubdle.xdl.gradle.version"
private const val XDL_EXTENSION: String = "xdl"

val xdlGradleVersion: GradleVersion
    get() = GradleVersion.version(systemProperty(XDL_GRADLE_VERSION))

fun xdlSandbox(sandboxPath: String, placeholders: Map<String, String> = emptyMap()): File {
    val resource: URL =
        checkNotNull(Thread.currentThread().contextClassLoader.getResource(sandboxPath)) {
            "The sandbox '$sandboxPath' does not exist"
        }
    val projectDir: File = Files.createTempDirectory(File(sandboxPath).name).toFile()
    File(resource.toURI()).copyRecursively(projectDir)
    val repository: String = Path.of(systemProperty(PLUGIN_UNDER_TEST_REPO)).toUri().toString()
    val version: String = systemProperty(PLUGIN_UNDER_TEST_VERSION)
    projectDir
        .walkTopDown()
        .filter { file: File -> file.isFile && file.extension == XDL_EXTENSION }
        .forEach { file: File ->
            val replacements: Map<String, String> =
                mapOf(MAVEN_LOCAL_TEST to repository, HUBDLE_VERSION to version) + placeholders
            val content: String =
                replacements.entries.fold(file.readText()) {
                    text: String,
                    replacement: Map.Entry<String, String> ->
                    text.replace(replacement.key, replacement.value)
                }
            file.writeText(content)
        }
    return projectDir
}

private fun systemProperty(name: String): String =
    checkNotNull(System.getProperty(name)) { "The '$name' system property is missing" }
