package hubdle.platform.tasks

import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.plugins.BasePlugin.ASSEMBLE_TASK_NAME
import org.gradle.api.plugins.BasePlugin.BUILD_GROUP
import org.gradle.api.tasks.TaskProvider
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault(because = "Lifecycle task")
public abstract class GenerateTask : DefaultTask() {

    init {
        group = BUILD_GROUP
    }

    public companion object {
        public const val NAME: String = "generate"

        public fun register(project: Project): TaskProvider<GenerateTask> {
            val generate: TaskProvider<GenerateTask> =
                project.tasks.register(NAME, GenerateTask::class.java)
            project.tasks
                .named { name: String -> name == ASSEMBLE_TASK_NAME }
                .configureEach { task: Task -> task.dependsOn(generate) }
            return generate
        }
    }
}
