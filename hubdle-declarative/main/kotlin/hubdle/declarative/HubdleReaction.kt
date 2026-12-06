package hubdle.declarative

import hubdle.platform.dsl.Hubdle
import hubdle.platform.isEffectivelyEnabled
import hubdle.platform.logLifecycle
import hubdle.platform.tasks.FixChecksTask
import hubdle.platform.tasks.GenerateTask
import hubdle.platform.tasks.PrepareKotlinIdeaImportTask
import hubdle.platform.tasks.TestsTask
import org.gradle.api.Project
import org.gradle.api.plugins.BasePlugin
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleReaction : Reaction<Hubdle, Project> {

    override fun on(data: Hubdle, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.pluginManager.apply(BasePlugin::class.java)
            FixChecksTask.register(project)
            GenerateTask.register(project)
            TestsTask.register(project)
            PrepareKotlinIdeaImportTask.register(project)
        }
    }

    companion object {
        const val NAME: String = "hubdle"
    }
}
