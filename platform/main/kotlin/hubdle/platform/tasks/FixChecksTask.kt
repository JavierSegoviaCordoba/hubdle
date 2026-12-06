package hubdle.platform.tasks

import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.tasks.TaskProvider
import org.gradle.language.base.plugins.LifecycleBasePlugin.VERIFICATION_GROUP
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault(because = "Lifecycle task")
public abstract class FixChecksTask : DefaultTask() {

    init {
        group = VERIFICATION_GROUP
    }

    public companion object {
        public const val NAME: String = "fixChecks"

        public fun register(project: Project): TaskProvider<FixChecksTask> =
            project.tasks.register(NAME, FixChecksTask::class.java)
    }
}
