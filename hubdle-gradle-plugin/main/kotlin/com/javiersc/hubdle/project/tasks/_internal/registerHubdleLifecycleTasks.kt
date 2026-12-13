package com.javiersc.hubdle.project.tasks._internal

import com.javiersc.hubdle.project.extensions._internal.createPrepareKotlinIdeaImport
import com.javiersc.hubdle.project.tasks._internal.lifecycle.CheckConventionsTask
import com.javiersc.hubdle.project.tasks._internal.lifecycle.FixChecksTask
import com.javiersc.hubdle.project.tasks._internal.lifecycle.GenerateTask
import com.javiersc.hubdle.project.tasks._internal.lifecycle.TestsTask
import org.gradle.api.Project

internal fun Project.registerHubdleLifecycleTasks() {
    FixChecksTask.register(this)
    GenerateTask.register(this)
    TestsTask.register(this)
    CheckConventionsTask.register(this)
    createPrepareKotlinIdeaImport()
}
