package hubdle.declarative.config.coverage

import org.gradle.api.DefaultTask
import org.gradle.api.Project
import org.gradle.api.tasks.TaskProvider
import org.gradle.language.base.plugins.LifecycleBasePlugin.VERIFICATION_GROUP
import org.gradle.work.DisableCachingByDefault

@DisableCachingByDefault(because = "Lifecycle task")
internal abstract class KoverReportTask : DefaultTask() {

    init {
        group = VERIFICATION_GROUP
        description = "Generates the Kover HTML and XML reports"
    }

    companion object {
        const val NAME: String = "koverReport"

        fun register(project: Project): TaskProvider<KoverReportTask> =
            project.tasks.register(NAME, KoverReportTask::class.java) { task: KoverReportTask ->
                task.dependsOn(KOVER_HTML_REPORT_TASK_NAME, KOVER_XML_REPORT_TASK_NAME)
            }
    }
}

private const val KOVER_HTML_REPORT_TASK_NAME: String = "koverHtmlReport"
private const val KOVER_XML_REPORT_TASK_NAME: String = "koverXmlReport"
