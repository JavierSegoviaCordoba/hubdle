package hubdle.declarative.config.install.pre.commits

import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.tasks.TaskProvider
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault(because = "Lifecycle task")
internal abstract class InstallPreCommitTask : DefaultTask() {

    init {
        group = INSTALL_GROUP
        description = "Installs the Git pre-commit hooks"
    }

    companion object {
        const val NAME: String = "installPreCommit"

        fun register(project: Project): TaskProvider<InstallPreCommitTask> =
            project.tasks.register(NAME, InstallPreCommitTask::class.java)
    }
}

internal const val INSTALL_GROUP: String = "install"

internal const val PRE_COMMITS_DIRECTORY: String = "install/pre-commits"
