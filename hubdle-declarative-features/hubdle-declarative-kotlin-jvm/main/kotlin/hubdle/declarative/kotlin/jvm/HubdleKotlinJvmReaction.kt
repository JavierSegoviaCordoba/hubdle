package hubdle.declarative.kotlin.jvm

import hubdle.declarative.kotlin.jvm.dsl.HubdleKotlinJvm
import hubdle.platform.configureDependencies
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.file.Directory
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.SourceSet
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal class HubdleKotlinJvmReaction : Reaction<HubdleKotlinJvm, Project> {

    override fun on(data: HubdleKotlinJvm, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.pluginManager.apply(KOTLIN_JVM_PLUGIN_ID)
            project.configureSourceSets()
            project.configureTestDependencies()
            project.configureSourceSetDependencies(data)
            project.configureTestFixtures(data)
            project.configureTestSourceSet(
                name = TEST_INTEGRATION,
                taskName = INTEGRATION_TEST,
                data = data.testIntegration(),
                hasTestFixtures = data.testFixtures().isPresent,
            )
            project.configureTestKitFunctionalTest(
                data = data.testFunctional(),
                hasTestFixtures = data.testFixtures().isPresent,
            )
            project.afterEvaluate { evaluated: Project ->
                val java: JavaPluginExtension =
                    evaluated.extensions.getByType(JavaPluginExtension::class.java)
                if (java.sourceSets.findByName(FUNCTIONAL_TEST) == null) {
                    evaluated.configureTestSourceSet(
                        name = TEST_FUNCTIONAL,
                        taskName = FUNCTIONAL_TEST,
                        data = data.testFunctional(),
                        hasTestFixtures = data.testFixtures().isPresent,
                    )
                }
            }
        }
    }

    private fun Project.configureSourceSets() {
        val java: JavaPluginExtension = extensions.getByType(JavaPluginExtension::class.java)
        java.sourceSets.configureEach { sourceSet: SourceSet ->
            sourceSet.java.setSrcDirs(sourceDirectories(sourceSet.name, JAVA))
            sourceSet.resources.setSrcDirs(sourceDirectories(sourceSet.name, RESOURCES))
        }
        val kotlin: KotlinJvmProjectExtension =
            extensions.getByType(KotlinJvmProjectExtension::class.java)
        kotlin.sourceSets.configureEach { sourceSet: KotlinSourceSet ->
            sourceSet.kotlin.setSrcDirs(sourceDirectories(sourceSet.name, KOTLIN))
            sourceSet.resources.setSrcDirs(sourceDirectories(sourceSet.name, RESOURCES))
        }
    }

    private fun Project.sourceDirectories(name: String, type: String): List<Provider<Directory>> {
        val directory: String = if (name == FUNCTIONAL_TEST) TEST_FUNCTIONAL else name
        return listOf(
            provider { layout.projectDirectory.dir("$directory/$type") },
            layout.buildDirectory.dir("$GENERATED/$directory/$type"),
        )
    }

    private fun Project.configureTestDependencies() {
        val kotlin: KotlinJvmProjectExtension =
            extensions.getByType(KotlinJvmProjectExtension::class.java)
        kotlin.sourceSets.named(SourceSet.TEST_SOURCE_SET_NAME).configure {
            sourceSet: KotlinSourceSet ->
            dependencies.add(sourceSet.implementationConfigurationName, KOTLIN_TEST)
        }
    }

    private fun Project.configureSourceSetDependencies(data: HubdleKotlinJvm) {
        val kotlin: KotlinJvmProjectExtension =
            extensions.getByType(KotlinJvmProjectExtension::class.java)
        kotlin.sourceSets.named(SourceSet.MAIN_SOURCE_SET_NAME).configure {
            sourceSet: KotlinSourceSet ->
            sourceSet.configureDependencies(data.main())
        }
        kotlin.sourceSets.named(SourceSet.TEST_SOURCE_SET_NAME).configure {
            sourceSet: KotlinSourceSet ->
            sourceSet.configureDependencies(data.test())
        }
    }

    companion object {
        const val NAME: String = "jvm"
        const val PATH: String = "hubdle.kotlin.jvm"
        private const val KOTLIN_JVM_PLUGIN_ID: String = "org.jetbrains.kotlin.jvm"
        const val KOTLIN_TEST: String = "org.jetbrains.kotlin:kotlin-test"
        private const val TEST_INTEGRATION: String = "testIntegration"
        private const val INTEGRATION_TEST: String = "integrationTest"
        private const val TEST_FUNCTIONAL: String = "testFunctional"
        private const val GENERATED: String = "generated"
        private const val JAVA: String = "java"
        private const val KOTLIN: String = "kotlin"
        private const val RESOURCES: String = "resources"
    }
}
