package com.javiersc.hubdle.logic

import com.javiersc.gradle.version.GradleVersion
import com.javiersc.semver.project.gradle.plugin.VersionMapper
import org.gradle.api.Project

fun Project.mapKotlinVersion(
    tagPrefix: String,
    mapVersion: (VersionMapper) -> Unit,
    defaultTagPrefix: String = tagPrefix,
) {
    val hasSameTagPrefix: Boolean = getSemverTagPrefixOrElse(defaultTagPrefix) == tagPrefix
    val kotlinVersion: String = kotlinVersion.get()
    if (kotlinVersion.isNotBlank() && hasSameTagPrefix) {
        val stage: String = semverStage.get()
        mapVersion { gradleVersion: GradleVersion ->
            gradleVersion.mapIfKotlinVersionIsProvided(kotlinVersion, stage)
        }
    }
}
