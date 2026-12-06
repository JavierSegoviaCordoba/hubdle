package hubdle.declarative.config.analysis

import javax.inject.Inject
import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.file.ProjectLayout
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.api.tasks.TaskProvider
import org.gradle.language.base.plugins.LifecycleBasePlugin.VERIFICATION_GROUP

@CacheableTask
internal abstract class GenerateHubdleDetektConfigTask
@Inject
constructor(objects: ObjectFactory, layout: ProjectLayout) : DefaultTask() {

    init {
        group = VERIFICATION_GROUP
        description = "Generates the detekt config that Hubdle adds to the default one"
    }

    @get:Input
    val config: Property<String> =
        objects.property(String::class.java).convention(HUBDLE_DETEKT_CONFIG)

    @get:OutputFile
    val configFile: RegularFileProperty =
        objects.fileProperty().convention(layout.buildDirectory.file(HUBDLE_DETEKT_CONFIG_PATH))

    @TaskAction
    fun generate() {
        configFile.get().asFile.writeText(config.get())
    }

    companion object {
        const val NAME: String = "generateHubdleDetektConfig"

        fun register(project: Project): TaskProvider<GenerateHubdleDetektConfigTask> =
            project.tasks.register(NAME, GenerateHubdleDetektConfigTask::class.java)
    }
}

private const val HUBDLE_DETEKT_CONFIG_PATH: String = "hubdle/detekt/detekt.yml"

private val HUBDLE_DETEKT_CONFIG: String =
    """
    |naming:
    |  PackageNaming:
    |    packagePattern: '[a-z]+(\.[a-z_][A-Za-z0-9_]*)*'
    |"""
        .trimMargin()
