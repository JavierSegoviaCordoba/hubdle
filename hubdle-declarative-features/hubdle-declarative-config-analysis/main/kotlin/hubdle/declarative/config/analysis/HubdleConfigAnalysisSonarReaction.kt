package hubdle.declarative.config.analysis

import hubdle.declarative.config.analysis.dsl.HubdleConfigAnalysisSonar
import hubdle.platform.HubdleProperties.Analysis.Sonar
import hubdle.platform.findPropertyOrEnvironmentVariable
import hubdle.platform.logLifecycle
import hubdle.platform.setHubdleValue
import java.io.File
import org.gradle.api.Project
import org.gradle.api.provider.Provider
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet
import org.sonarqube.gradle.SonarExtension
import org.sonarqube.gradle.SonarProperties

internal class HubdleConfigAnalysisSonarReaction : Reaction<HubdleConfigAnalysisSonar, Project> {

    override fun on(data: HubdleConfigAnalysisSonar, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureSonar(data)
        }
    }

    private fun Project.configureSonar(data: HubdleConfigAnalysisSonar) {
        pluginManager.apply(SONARQUBE_PLUGIN_ID)
        val dslProjectKey: String? = data.projectKey().orNull
        if (dslProjectKey != null) setHubdleValue(Sonar.ProjectKey, dslProjectKey)
        val hostUrl: String = data.hostUrl().orProperty(this, Sonar.HostUrl, DEFAULT_HOST_URL)
        val token: String = data.token().orProperty(this, Sonar.Token, "")
        val organization: String = data.organization().orProperty(this, Sonar.Organization, "")
        val projectKey: String = data.projectKey().orProperty(this, Sonar.ProjectKey, "")
        val projectName: String = data.projectName().orProperty(this, Sonar.ProjectName, "")
        logLifecycle(data, NAME) { "Project '$path' is analyzed by Sonar on '$hostUrl'" }
        extensions.configure(SonarExtension::class.java) { sonar: SonarExtension ->
            sonar.isSkipProject = false
            sonar.properties { properties: SonarProperties ->
                val buildDir: File = layout.buildDirectory.asFile.get()
                val directories: Map<Boolean, List<String>> = kotlinDirectories()
                properties.property("sonar.coverage.exclusions", TESTS_GLOBS)
                properties.property(
                    "sonar.coverage.jacoco.xmlReportPaths",
                    "$buildDir/reports/kover/xml/report.xml",
                )
                properties.property("sonar.exclusions", "$buildDir/**/*")
                properties.property("sonar.host.url", hostUrl)
                properties.property(
                    "sonar.kotlin.detekt.reportPaths",
                    "$buildDir/reports/detekt/detekt.xml",
                )
                properties.property("sonar.organization", organization)
                properties.property("sonar.projectName", projectName)
                properties.property("sonar.projectKey", projectKey)
                properties.property("sonar.sources", directories[false].orEmpty())
                properties.property("sonar.tests", directories[true].orEmpty())
                properties.property("sonar.token", token)
            }
        }
    }

    private fun Provider<String>.orProperty(
        project: Project,
        name: String,
        default: String,
    ): String = orNull ?: project.findPropertyOrEnvironmentVariable(name, name) ?: default

    private fun Project.kotlinDirectories(): Map<Boolean, List<String>> {
        val buildDir: File = layout.buildDirectory.asFile.get()
        val sourceSets: List<KotlinSourceSet> =
            extensions
                .findByType(KotlinProjectExtension::class.java)
                ?.sourceSets
                ?.toList()
                .orEmpty()
        return sourceSets
            .flatMap { sourceSet: KotlinSourceSet -> sourceSet.kotlin.srcDirs }
            .filter { directory: File -> directory.exists() && !directory.startsWith(buildDir) }
            .distinct()
            .groupBy(
                keySelector = { directory: File -> directory.isTestDirectory(projectDir) },
                valueTransform = File::getPath,
            )
    }

    private fun File.isTestDirectory(projectDir: File): Boolean =
        relativeTo(projectDir).invariantSeparatorsPath.split("/").any { name: String ->
            when {
                name == "test" -> true
                name.contains("testFixtures", ignoreCase = true) -> false
                name.startsWith("test") -> true
                name.endsWith("Test") -> true
                else -> false
            }
        }

    companion object {
        const val NAME: String = "sonar"
        const val PATH: String = "hubdle.config.analysis.sonar"
        private const val SONARQUBE_PLUGIN_ID: String = "org.sonarqube"
        private const val DEFAULT_HOST_URL: String = "https://sonarcloud.io"
        private val TESTS_GLOBS: List<String> =
            listOf(
                "test/kotlin/**",
                "**/test/kotlin/**",
                "*Test/kotlin/**",
                "**/*Test/kotlin/**",
                "testFunctional/kotlin/**",
                "**/testFunctional/kotlin/**",
                "functionalTest/kotlin/**",
                "**/functionalTest/kotlin/**",
                "testIntegration/kotlin/**",
                "**/testIntegration/kotlin/**",
                "integrationTest/kotlin/**",
                "**/integrationTest/kotlin/**",
            )
    }
}
