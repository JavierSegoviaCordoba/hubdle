package com.javiersc.hubdle.logic

import com.javiersc.gradle.properties.extensions.getStringProperty
import org.gradle.api.Project
import org.gradle.api.provider.Provider

val Project.semverStage: Provider<String>
    get() = getStringProperty("semver.stage").orElse("")
