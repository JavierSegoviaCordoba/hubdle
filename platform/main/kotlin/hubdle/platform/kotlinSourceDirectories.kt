package hubdle.platform

import com.android.build.api.dsl.AndroidSourceDirectorySet
import com.android.build.api.dsl.AndroidSourceSet
import com.android.build.api.dsl.CommonExtension
import java.io.File
import org.gradle.api.Project
import org.gradle.api.file.SourceDirectorySet
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

public fun Project.kotlinSourceDirectories(): List<File> =
    kotlinSourceSetsDirectories(KotlinSourceSet::kotlin) +
        androidSourceSetsDirectories(AndroidSourceSet::kotlin)

public fun Project.kotlinResourcesDirectories(): List<File> =
    kotlinSourceSetsDirectories(KotlinSourceSet::resources) +
        androidSourceSetsDirectories(AndroidSourceSet::resources)

private fun Project.kotlinSourceSetsDirectories(
    directories: (KotlinSourceSet) -> SourceDirectorySet
): List<File> =
    extensions
        .findByType(KotlinProjectExtension::class.java)
        ?.sourceSets
        ?.flatMap { sourceSet: KotlinSourceSet -> directories(sourceSet).srcDirs }
        .orEmpty()

private fun Project.androidSourceSetsDirectories(
    directories: (AndroidSourceSet) -> AndroidSourceDirectorySet
): List<File> =
    extensions
        .findByType(CommonExtension::class.java)
        ?.sourceSets
        ?.flatMap { sourceSet: AndroidSourceSet -> directories(sourceSet).directories }
        ?.map(::file)
        .orEmpty()
