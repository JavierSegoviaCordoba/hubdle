package com.javiersc.gradle.project.test.extensions

import org.gradle.api.Project
import org.gradle.api.internal.project.ProjectInternal

internal fun Project.evaluate() {
    val project: ProjectInternal = this as ProjectInternal
    project.evaluate()
}
