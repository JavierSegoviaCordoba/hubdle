package com.javiersc.hubdle.project.gradle

import com.javiersc.hubdle.project.extensions.gradle._internal.gradleTestJvmArguments
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import kotlin.test.Test

/** The same arguments that Gradle 9.9 gives the tests of a plugin, for each Java version. */
internal class GradleTestJvmArgumentsTest {

    @Test
    fun `no arguments before java 9`() {
        gradleTestJvmArguments(javaMajorVersion = 8).shouldBeEmpty()
    }

    @Test
    fun `java 9 to 23 open the jdk modules`() {
        gradleTestJvmArguments(javaMajorVersion = 9).shouldContainExactly(java9Arguments)
        gradleTestJvmArguments(javaMajorVersion = 23).shouldContainExactly(java9Arguments)
    }

    @Test
    fun `java 24 and later also allow unsafe memory and native access`() {
        val java24Arguments: List<String> =
            java9Arguments +
                listOf(
                    "--sun-misc-unsafe-memory-access=allow",
                    "--enable-native-access=ALL-UNNAMED",
                )
        gradleTestJvmArguments(javaMajorVersion = 24).shouldContainExactly(java24Arguments)
        gradleTestJvmArguments(javaMajorVersion = 25).shouldContainExactly(java24Arguments)
    }

    private val java9Arguments: List<String> =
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
}
