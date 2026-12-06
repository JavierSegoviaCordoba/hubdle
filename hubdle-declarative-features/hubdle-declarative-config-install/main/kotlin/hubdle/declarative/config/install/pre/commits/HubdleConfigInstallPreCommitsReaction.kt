package hubdle.declarative.config.install.pre.commits

import hubdle.declarative.config.install.dsl.HubdleConfigInstallPreCommits
import hubdle.platform.logLifecycle
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleConfigInstallPreCommitsReaction :
    Reaction<HubdleConfigInstallPreCommits, Project> {

    override fun on(data: HubdleConfigInstallPreCommits, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configurePreCommits(data)
        }
    }

    private fun Project.configurePreCommits(data: HubdleConfigInstallPreCommits) {
        if (this != rootProject) {
            throw GradleException("Hubdle `install` must be configured only in the root project")
        }
        val installPreCommit: TaskProvider<InstallPreCommitTask> =
            InstallPreCommitTask.register(this)
        val writeFilePreCommit: TaskProvider<WriteFilePreCommitTask> =
            WriteFilePreCommitTask.register(this)
        val preCommits: Map<String, Provider<Boolean>> =
            mapOf(
                TESTS to data.tests(),
                APPLY_FORMAT to data.applyFormat(),
                ASSEMBLE to data.assemble(),
                CHECK_ANALYSIS to data.checkAnalysis(),
                CHECK_API to data.checkApi(),
                CHECK_FORMAT to data.checkFormat(),
                DUMP_API to data.dumpApi(),
            )
        preCommits
            .filterValues { enabled: Provider<Boolean> -> enabled.get() }
            .keys
            .forEach { command: String ->
                val installGradlewPreCommit: TaskProvider<InstallGradlewPreCommitTask> =
                    InstallGradlewPreCommitTask.register(this, command)
                installGradlewPreCommit.configure { task: InstallGradlewPreCommitTask ->
                    task.finalizedBy(writeFilePreCommit)
                }
                installPreCommit.configure { task: InstallPreCommitTask ->
                    task.dependsOn(installGradlewPreCommit)
                }
            }
    }

    companion object {
        const val NAME: String = "preCommits"
        const val PATH: String = "hubdle.config.install.preCommits"
        private const val TESTS: String = "tests"
        private const val APPLY_FORMAT: String = "applyFormat"
        private const val ASSEMBLE: String = "assemble"
        private const val CHECK_ANALYSIS: String = "checkAnalysis"
        private const val CHECK_API: String = "checkApi"
        private const val CHECK_FORMAT: String = "checkFormat"
        private const val DUMP_API: String = "dumpApi"
    }
}
