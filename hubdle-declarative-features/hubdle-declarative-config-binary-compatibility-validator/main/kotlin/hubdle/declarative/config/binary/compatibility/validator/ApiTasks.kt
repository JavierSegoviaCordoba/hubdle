package hubdle.declarative.config.binary.compatibility.validator

import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.tasks.TaskProvider
import org.gradle.language.base.plugins.LifecycleBasePlugin.VERIFICATION_GROUP
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault(because = "Lifecycle task")
internal abstract class CheckApiTask : DefaultTask() {

    init {
        group = VERIFICATION_GROUP
        description = "Checks the public API with the binary compatibility validator"
    }

    companion object {
        const val NAME: String = "checkApi"

        fun register(project: Project): TaskProvider<CheckApiTask> =
            project.tasks.register(NAME, CheckApiTask::class.java) { task: CheckApiTask ->
                task.dependsOn(project.tasks.named { name: String -> name == API_CHECK_TASK_NAME })
            }
    }
}

@DisableCachingByDefault(because = "Lifecycle task")
internal abstract class DumpApiTask : DefaultTask() {

    init {
        group = VERIFICATION_GROUP
        description = "Dumps the public API with the binary compatibility validator"
    }

    companion object {
        const val NAME: String = "dumpApi"

        fun register(project: Project): TaskProvider<DumpApiTask> =
            project.tasks.register(NAME, DumpApiTask::class.java) { task: DumpApiTask ->
                task.dependsOn(project.tasks.named { name: String -> name == API_DUMP_TASK_NAME })
            }
    }
}

private const val API_CHECK_TASK_NAME: String = "apiCheck"
private const val API_DUMP_TASK_NAME: String = "apiDump"
