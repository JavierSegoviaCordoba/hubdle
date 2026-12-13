package com.javiersc.hubdle.project.extensions.gradle._internal

import com.javiersc.hubdle.project.extensions._internal.FUNCTIONAL_TEST
import org.gradle.api.Project
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.kotlin.dsl.the

internal val Project.testKitFunctionalTestSourceSet: SourceSet?
    get() = the<SourceSetContainer>().findByName(FUNCTIONAL_TEST)
