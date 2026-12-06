package com.javiersc.hubdle.logic

import com.javiersc.gradle.version.GradleVersion
import com.javiersc.gradle.version.isSnapshot

fun GradleVersion.mapIfKotlinVersionIsProvided(kotlinVersion: String, semverStage: String): String {
    val isKotlinDevVersion: Boolean =
        kotlinVersion.isKotlinDevVersion() || kotlinVersion.contains("dev")
    val isSnapshotStage: Boolean = isSnapshot || semverStage.isSnapshot

    val newVersion: String =
        if (isKotlinDevVersion || isSnapshotStage) {
            "$major.$minor.$patch+$kotlinVersion-SNAPSHOT"
        } else {
            "$major.$minor.$patch+$kotlinVersion"
        }
    return newVersion
}

private fun String.isKotlinDevVersion(): Boolean =
    matches(Regex("""(0|[1-9]\d*)\.(0|[1-9]\d*)\.(0|[1-9]\d*)-dev-(0|[1-9]\d*)"""))
