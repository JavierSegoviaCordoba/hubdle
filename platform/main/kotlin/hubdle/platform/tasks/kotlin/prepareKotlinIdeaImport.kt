package hubdle.platform.tasks.kotlin

import org.gradle.api.Project
import org.gradle.api.Task

public val Project.prepareKotlinIdeaImport: Task
    get() = tasks.maybeCreate("prepareKotlinIdeaImport")
