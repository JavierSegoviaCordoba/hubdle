package hubdle.declarative.config.coverage

import hubdle.declarative.config.coverage.dsl.HubdleConfigCoverage
import hubdle.platform.logLifecycle
import hubdle.platform.tasks.TestsTask
import hubdle.platform.withKotlin
import kotlinx.kover.gradle.plugin.dsl.KoverCurrentProjectVariantsConfig
import kotlinx.kover.gradle.plugin.dsl.KoverHtmlTaskConfig
import kotlinx.kover.gradle.plugin.dsl.KoverProjectExtension
import kotlinx.kover.gradle.plugin.dsl.KoverReportSetConfig
import kotlinx.kover.gradle.plugin.dsl.KoverReportsConfig
import kotlinx.kover.gradle.plugin.dsl.KoverVariantSources
import kotlinx.kover.gradle.plugin.dsl.KoverXmlTaskConfig
import org.gradle.api.Project
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal class HubdleConfigCoverageReaction : Reaction<HubdleConfigCoverage, Project> {

    override fun on(data: HubdleConfigCoverage, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureCoverage(data)
        }
    }

    private fun Project.configureCoverage(data: HubdleConfigCoverage) {
        pluginManager.apply(KOVER_PLUGIN_ID)
        val kover: KoverProjectExtension = extensions.getByType(KoverProjectExtension::class.java)
        val jacocoVersion: String? = data.jacoco().orNull
        if (jacocoVersion != null) {
            kover.useJacoco(jacocoVersion)
            logLifecycle(data, NAME) { "Project '$path' uses JaCoCo '$jacocoVersion'" }
        }
        configureReports(kover)
        excludeTestSourceSets(kover)
        mergeIntoRootProject()
        val koverReport: TaskProvider<KoverReportTask> = KoverReportTask.register(this)
        tasks.withType(TestsTask::class.java).configureEach { task: TestsTask ->
            task.dependsOn(koverReport)
        }
    }

    private fun Project.configureReports(kover: KoverProjectExtension) {
        val buildDir: DirectoryProperty = layout.buildDirectory
        kover.reports { reports: KoverReportsConfig ->
            reports.total { total: KoverReportSetConfig ->
                total.html { html: KoverHtmlTaskConfig ->
                    html.htmlDir.set(buildDir.dir(HTML_REPORT_DIR))
                }
                total.xml { xml: KoverXmlTaskConfig ->
                    xml.xmlFile.set(buildDir.file(XML_REPORT_FILE))
                }
            }
        }
    }

    private fun Project.excludeTestSourceSets(kover: KoverProjectExtension) {
        withKotlin { kotlin: KotlinProjectExtension ->
            kover.currentProject { currentProject: KoverCurrentProjectVariantsConfig ->
                currentProject.sources { sources: KoverVariantSources ->
                    sources.excludedSourceSets.addAll(
                        provider {
                            kotlin.sourceSets.map(KotlinSourceSet::getName).filter { name: String ->
                                name.isTestSourceSet
                            }
                        }
                    )
                }
            }
        }
    }

    private fun Project.mergeIntoRootProject() {
        if (this == rootProject) return
        val projectPath: String = path
        rootProject.pluginManager.withPlugin(KOVER_PLUGIN_ID) { _: AppliedPlugin ->
            val dependency: Any = rootProject.dependencies.project(mapOf(PATH_KEY to projectPath))
            rootProject.dependencies.add(KOVER_CONFIGURATION_NAME, dependency)
        }
    }

    private val String.isTestSourceSet: Boolean
        get() =
            when {
                this == TEST -> true
                contains(TEST_FIXTURES, ignoreCase = true) -> false
                startsWith(TEST) -> true
                endsWith(TEST.replaceFirstChar(Char::uppercaseChar)) -> true
                else -> false
            }

    companion object {
        const val NAME: String = "coverage"
        const val PATH: String = "hubdle.config.coverage"
        private const val KOVER_PLUGIN_ID: String = "org.jetbrains.kotlinx.kover"
        private const val KOVER_CONFIGURATION_NAME: String = "kover"
        private const val PATH_KEY: String = "path"
        private const val HTML_REPORT_DIR: String = "reports/kover/html/"
        private const val XML_REPORT_FILE: String = "reports/kover/xml/report.xml"
        private const val TEST: String = "test"
        private const val TEST_FIXTURES: String = "testFixtures"
    }
}
