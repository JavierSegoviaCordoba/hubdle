package com.javiersc.hubdle.logic

import com.javiersc.gradle.version.GradleVersion
import com.javiersc.hubdle.project.extensions.config.versioning.semver.HubdleConfigVersioningSemverExtension

fun HubdleConfigVersioningSemverExtension.tagPrefixWithKotlinVersion(
    tagPrefix: String,
    defaultTagPrefix: String = tagPrefix,
) {
    this.tagPrefix.set(tagPrefix)
    val hasSameTagPrefix: Boolean = project.getSemverTagPrefixOrElse(defaultTagPrefix) == tagPrefix
    val kotlinVersion: String = project.kotlinVersion.get()
    if (kotlinVersion.isNotBlank() && hasSameTagPrefix) {
        val stage: String = project.semverStage.get()
        mapVersion { gradleVersion: GradleVersion ->
            gradleVersion.mapIfKotlinVersionIsProvided(kotlinVersion, stage)
        }
    }
}
