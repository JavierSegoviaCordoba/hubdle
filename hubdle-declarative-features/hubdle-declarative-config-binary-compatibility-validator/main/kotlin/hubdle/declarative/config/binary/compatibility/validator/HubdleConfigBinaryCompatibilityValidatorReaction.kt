package hubdle.declarative.config.binary.compatibility.validator

import hubdle.declarative.config.binary.compatibility.validator.dsl.HubdleConfigBinaryCompatibilityValidator
import hubdle.platform.logLifecycle
import hubdle.platform.tasks.FixChecksTask
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleConfigBinaryCompatibilityValidatorReaction :
    Reaction<HubdleConfigBinaryCompatibilityValidator, Project> {

    override fun on(
        data: HubdleConfigBinaryCompatibilityValidator,
        project: Project,
        scope: ReactionScope,
    ) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureBinaryCompatibilityValidator()
        }
    }

    private fun Project.configureBinaryCompatibilityValidator() {
        if (this != rootProject) {
            throw GradleException("`$NAME` must be applied only on the root project")
        }
        pluginManager.apply(BINARY_COMPATIBILITY_VALIDATOR_PLUGIN_ID)
        allprojects { allproject: Project ->
            CheckApiTask.register(allproject)
            val dumpApi: TaskProvider<DumpApiTask> = DumpApiTask.register(allproject)
            tasks.withType(FixChecksTask::class.java).configureEach { task: FixChecksTask ->
                task.dependsOn(dumpApi)
            }
        }
    }

    companion object {
        const val NAME: String = "binaryCompatibilityValidator"
        const val PATH: String = "hubdle.config.binaryCompatibilityValidator"
        private const val BINARY_COMPATIBILITY_VALIDATOR_PLUGIN_ID: String =
            "org.jetbrains.kotlinx.binary-compatibility-validator"
    }
}
