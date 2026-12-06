package com.javiersc.hubdle.project.extensions.gradle._internal

import com.javiersc.hubdle.project.extensions._internal.TEST_FUNCTIONAL
import com.javiersc.hubdle.project.extensions._internal.TEST_KIT_FUNCTIONAL_TEST
import java.io.File
import org.gradle.api.Project
import org.gradle.api.file.SourceDirectorySet
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.kotlin.dsl.the

internal fun Project.remapTestKitFunctionalTestDirs(sourceSet: SourceSet) {
    val kotlin: SourceDirectorySet? =
        (sourceSet as ExtensionAware).extensions.findByName("kotlin") as? SourceDirectorySet
    for (directories in listOfNotNull(sourceSet.java, kotlin, sourceSet.resources)) {
        directories.setSrcDirs(
            directories.srcDirs.map { dir: File -> remapTestKitFunctionalTestDir(dir) }
        )
    }
}

internal val Project.testKitFunctionalTestSourceSet: SourceSet?
    get() = the<SourceSetContainer>().findByName(TEST_KIT_FUNCTIONAL_TEST)

private fun Project.remapTestKitFunctionalTestDir(dir: File): File {
    val generatedDir: File = layout.buildDirectory.dir("generated").get().asFile
    for (root in listOf(projectDir, generatedDir)) {
        val relativePath: String = dir.relativeToOrNull(root)?.invariantSeparatorsPath ?: continue
        if (relativePath.startsWith("$TEST_KIT_FUNCTIONAL_TEST/")) {
            return root.resolve(
                TEST_FUNCTIONAL + relativePath.removePrefix(TEST_KIT_FUNCTIONAL_TEST)
            )
        }
    }
    return dir
}
