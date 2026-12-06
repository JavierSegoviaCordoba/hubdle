package com.javiersc.hubdle.logic

import com.javiersc.gradle.properties.extensions.getStringProperty
import org.gradle.api.Project

val Project.semverStage: String
    get() = getStringProperty("semver.stage").orNull.orEmpty()
