package com.javiersc.hubdle.project.extensions.gradle._internal

import org.gradle.api.provider.Provider
import org.gradle.api.tasks.Input
import org.gradle.process.CommandLineArgumentProvider

/**
 * The JVM arguments that `java-gradle-plugin` gives the tests of a Gradle plugin, for the tests of
 * a Gradle library. `ProjectBuilder` needs them on Java 9 and later, else it fails because the
 * `java.base` module doesn't open `java.lang`.
 *
 * It only needs the Java version of the test task, so it works with the configuration cache and
 * Isolated Projects.
 */
// TODO: remove it once `ProjectBuilder` works on Java 9 and later without opening the JDK modules,
//  https://github.com/gradle/gradle/issues/22317
internal class GradleTestJvmArguments(@get:Input val javaMajorVersion: Provider<Int>) :
    CommandLineArgumentProvider {

    override fun asArguments(): Iterable<String> = gradleTestJvmArguments(javaMajorVersion.get())
}

/**
 * Mirrors Gradle's internal `JpmsConfiguration.forDaemonProcesses(javaMajorVersion, true)`, which
 * `java-gradle-plugin` adds to the test tasks of a plugin (Gradle 9.9). It is copied instead of
 * called because that class is internal to Gradle.
 */
internal fun gradleTestJvmArguments(javaMajorVersion: Int): List<String> =
    when {
        javaMajorVersion < 9 -> emptyList()
        javaMajorVersion < 24 -> gradleJpmsArguments9
        else -> gradleJpmsArguments9 + gradleJpmsArguments24
    }

private val gradleJpmsArguments9: List<String> =
    listOf(
        "--add-opens=java.base/java.lang=ALL-UNNAMED",
        "--add-opens=java.base/java.lang.invoke=ALL-UNNAMED",
        "--add-opens=java.base/java.util=ALL-UNNAMED",
        "--add-opens=java.prefs/java.util.prefs=ALL-UNNAMED",
        "--add-exports=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED",
        "--add-exports=jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED",
        "--add-opens=java.base/java.nio.charset=ALL-UNNAMED",
        "--add-opens=java.base/java.net=ALL-UNNAMED",
        "--add-opens=java.base/java.util.concurrent=ALL-UNNAMED",
        "--add-opens=java.base/java.util.concurrent.atomic=ALL-UNNAMED",
        "--add-opens=java.xml/javax.xml.namespace=ALL-UNNAMED",
        "--add-opens=java.base/java.time=ALL-UNNAMED",
    )

private val gradleJpmsArguments24: List<String> =
    listOf("--sun-misc-unsafe-memory-access=allow", "--enable-native-access=ALL-UNNAMED")
