package hubdle.declarative

import hubdle.platform.dsl.Hubdle
import hubdle.platform.isEffectivelyEnabled
import hubdle.platform.logLifecycle
import hubdle.platform.tasks.kotlin.prepareKotlinIdeaImport
import hubdle.platform.tasks.lifecycle.FixChecksTask
import hubdle.platform.tasks.lifecycle.GenerateTask
import hubdle.platform.tasks.lifecycle.TestsTask
import org.gradle.api.Project
import org.gradle.api.plugins.BasePlugin
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.gradle.kotlin.dsl.apply

public class HubdleReaction : Reaction<Hubdle, Project> {

    override fun on(data: Hubdle, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.pluginManager.apply(BasePlugin::class)
            project.registerHubdleLifecycleTasks(data)
            project.registerPrepareKotlinIdeaImportTask(data)
        }
    }

    private fun Project.registerHubdleLifecycleTasks(data: Hubdle) {
        FixChecksTask.register(this).also { logRegisteringTask(data, FixChecksTask.NAME) }
        GenerateTask.register(this).also { logRegisteringTask(data, GenerateTask.NAME) }
        TestsTask.register(this).also { logRegisteringTask(data, TestsTask.NAME) }
    }

    private fun Project.registerPrepareKotlinIdeaImportTask(data: Hubdle) {
        logRegisteringTask(data, prepareKotlinIdeaImport.name)
    }

    private fun Project.logRegisteringTask(data: Hubdle, taskName: String) {
        logLifecycle(data, NAME) { "Registering '$taskName' task" }
    }

    public companion object {
        public const val NAME: String = "hubdle"
    }
}
