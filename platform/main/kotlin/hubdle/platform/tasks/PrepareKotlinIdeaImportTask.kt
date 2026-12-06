package hubdle.platform.tasks

import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.tasks.TaskProvider
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault(because = "Lifecycle task")
public abstract class PrepareKotlinIdeaImportTask : DefaultTask() {

    public companion object {
        public const val NAME: String = "prepareKotlinIdeaImport"

        public fun register(project: Project): TaskProvider<PrepareKotlinIdeaImportTask> =
            project.tasks.register(NAME, PrepareKotlinIdeaImportTask::class.java)
    }
}
