@file:Suppress("PackageDirectoryMismatch")

package com.kotlin.jvm.sandbox.project.gradle.library

import kotlin.test.Test
import org.gradle.api.Project
import org.gradle.testfixtures.ProjectBuilder

class ExampleLibraryTest {

    // `ProjectBuilder` fails on Java 9 and later without the JVM arguments `library()` adds
    @Test
    fun exampleProject() {
        val project: Project = ProjectBuilder.builder().withName("example").build()
        require(project.isExample())
    }
}
