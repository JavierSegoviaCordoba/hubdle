package hubdle.platform.tasks

import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.tasks.testing.Test
import org.gradle.language.base.plugins.LifecycleBasePlugin.CHECK_TASK_NAME
import org.gradle.language.base.plugins.LifecycleBasePlugin.VERIFICATION_GROUP
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault(because = "Lifecycle task")
public abstract class TestsTask : DefaultTask() {

    init {
        group = VERIFICATION_GROUP
    }

    public companion object {
        public const val NAME: String = "tests"

        public fun register(project: Project): TaskProvider<TestsTask> {
            val tests: TaskProvider<TestsTask> =
                project.tasks.register(NAME, TestsTask::class.java) { task: TestsTask ->
                    task.dependsOn(project.tasks.withType(Test::class.java))
                }
            project.tasks
                .named { name: String -> name == CHECK_TASK_NAME }
                .configureEach { task: Task -> task.dependsOn(tests) }
            return tests
        }
    }
}
