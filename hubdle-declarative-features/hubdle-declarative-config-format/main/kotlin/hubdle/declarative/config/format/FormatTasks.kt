package hubdle.declarative.config.format

import hubdle.platform.tasks.FixChecksTask
import hubdle.platform.withKotlin
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.tasks.TaskProvider
import org.gradle.language.base.plugins.LifecycleBasePlugin
import org.gradle.language.base.plugins.LifecycleBasePlugin.CHECK_TASK_NAME
import org.gradle.language.base.plugins.LifecycleBasePlugin.VERIFICATION_GROUP
import org.gradle.work.DisableCachingByDefault
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension

@DisableCachingByDefault(because = "Lifecycle task")
internal abstract class CheckFormatTask : DefaultTask() {

    init {
        group = VERIFICATION_GROUP
    }

    companion object {
        const val NAME: String = "checkFormat"

        fun register(project: Project): TaskProvider<CheckFormatTask> =
            project.tasks.register(NAME, CheckFormatTask::class.java) { task: CheckFormatTask ->
                task.dependsOn(SPOTLESS_CHECK_TASK_NAME)
            }
    }
}

@DisableCachingByDefault(because = "Lifecycle task")
internal abstract class CheckKotlinFormatTask : DefaultTask() {

    init {
        group = VERIFICATION_GROUP
    }

    companion object {
        const val NAME: String = "checkKotlinFormat"

        fun register(project: Project): TaskProvider<CheckKotlinFormatTask> =
            project.tasks.register(NAME, CheckKotlinFormatTask::class.java) {
                task: CheckKotlinFormatTask ->
                task.dependsOn(SPOTLESS_KOTLIN_CHECK_TASK_NAME)
            }
    }
}

@DisableCachingByDefault(because = "Lifecycle task")
internal abstract class ApplyFormatTask : DefaultTask() {

    init {
        group = VERIFICATION_GROUP
    }

    companion object {
        const val NAME: String = "applyFormat"

        fun register(project: Project): TaskProvider<ApplyFormatTask> =
            project.tasks.register(NAME, ApplyFormatTask::class.java) { task: ApplyFormatTask ->
                task.dependsOn(SPOTLESS_APPLY_TASK_NAME)
            }
    }
}

@DisableCachingByDefault(because = "Lifecycle task")
internal abstract class ApplyKotlinFormatTask : DefaultTask() {

    init {
        group = VERIFICATION_GROUP
    }

    companion object {
        const val NAME: String = "applyKotlinFormat"

        fun register(project: Project): TaskProvider<ApplyKotlinFormatTask> =
            project.tasks.register(NAME, ApplyKotlinFormatTask::class.java) {
                task: ApplyKotlinFormatTask ->
                task.dependsOn(SPOTLESS_KOTLIN_APPLY_TASK_NAME)
            }
    }
}

internal object FormatTasks {

    fun register(project: Project) {
        val checkFormat: TaskProvider<CheckFormatTask> = CheckFormatTask.register(project)
        project.plugins.withType(LifecycleBasePlugin::class.java) { _: LifecycleBasePlugin ->
            project.tasks.named(CHECK_TASK_NAME).configure { task: Task ->
                task.dependsOn(checkFormat)
            }
        }
        val applyFormat: TaskProvider<ApplyFormatTask> = ApplyFormatTask.register(project)
        project.tasks.withType(FixChecksTask::class.java).configureEach { task: FixChecksTask ->
            task.dependsOn(applyFormat)
        }
        project.withKotlin { _: KotlinProjectExtension ->
            val checkKotlinFormat: TaskProvider<CheckKotlinFormatTask> =
                CheckKotlinFormatTask.register(project)
            checkFormat.configure { task: CheckFormatTask -> task.dependsOn(checkKotlinFormat) }
            val applyKotlinFormat: TaskProvider<ApplyKotlinFormatTask> =
                ApplyKotlinFormatTask.register(project)
            applyFormat.configure { task: ApplyFormatTask -> task.dependsOn(applyKotlinFormat) }
        }
    }
}

private const val SPOTLESS_CHECK_TASK_NAME: String = "spotlessCheck"
private const val SPOTLESS_KOTLIN_CHECK_TASK_NAME: String = "spotlessKotlinCheck"
private const val SPOTLESS_APPLY_TASK_NAME: String = "spotlessApply"
private const val SPOTLESS_KOTLIN_APPLY_TASK_NAME: String = "spotlessKotlinApply"
