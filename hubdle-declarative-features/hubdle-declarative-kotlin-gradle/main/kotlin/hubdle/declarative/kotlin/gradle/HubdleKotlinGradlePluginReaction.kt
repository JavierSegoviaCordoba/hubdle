package hubdle.declarative.kotlin.gradle

import hubdle.declarative.kotlin.gradle.HubdleCatalogVersions.JAVIERSC_GRADLE_EXTENSIONS
import hubdle.declarative.kotlin.gradle.HubdleKotlinGradleLibraryReaction.Companion.TEST_KIT_PLUGIN_ID
import hubdle.declarative.kotlin.gradle.dsl.HubdleKotlinGradlePlugin
import hubdle.declarative.kotlin.gradle.dsl.HubdleKotlinGradlePluginDeclaration
import hubdle.declarative.kotlin.jvm.configureKotlinJvm
import hubdle.declarative.kotlin.jvm.configureKotlinJvmTestCompilation
import hubdle.platform.HubdleProperties
import hubdle.platform.KotlinSourceSetNames.FunctionalTest
import hubdle.platform.KotlinSourceSetNames.Main
import hubdle.platform.KotlinSourceSetNames.Test
import hubdle.platform.KotlinSourceSetNames.TestFixtures
import hubdle.platform.KotlinSourceSetNames.TestFunctional
import hubdle.platform.KotlinSourceSetNames.TestIntegration
import hubdle.platform.hubdleValue
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.artifacts.dsl.DependencyHandler
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.tasks.testing.Test as TestTask
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.gradle.kotlin.dsl.gradleKotlinDsl
import org.gradle.plugin.devel.GradlePluginDevelopmentExtension
import org.gradle.plugin.devel.PluginDeclaration
import org.gradle.plugin.devel.tasks.ValidatePlugins

internal class HubdleKotlinGradlePluginReaction : Reaction<HubdleKotlinGradlePlugin, Project> {

    override fun on(data: HubdleKotlinGradlePlugin, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureKotlinJvm(
                main = data.main(),
                test = data.test(),
                testFixtures = data.testFixtures(),
                testIntegration = data.testIntegration(),
                sourceSetDirectories = mapOf(FunctionalTest to TestFunctional),
            )
            project.pluginManager.apply(JAVA_GRADLE_PLUGIN_ID)
            project.pluginManager.apply(MAVEN_PUBLISH_PLUGIN_ID)
            project.pluginManager.apply(TEST_KIT_PLUGIN_ID)
            project.configureFunctionalTest(data)
            project.configureGradlePlugin(data)
            project.configureValidatePlugins(data)
            if (data.extendedGradle().get()) project.configureExtendedGradle(data)
        }
    }

    private fun Project.configureFunctionalTest(data: HubdleKotlinGradlePlugin) {
        val java: JavaPluginExtension = extensions.getByType(JavaPluginExtension::class.java)
        java.sourceSets
            .named { name: String -> name == FunctionalTest }
            .configureEach { _: SourceSet ->
                val testTask: TaskProvider<TestTask> =
                    tasks.named(FunctionalTest, TestTask::class.java)
                configureKotlinJvmTestCompilation(
                    name = FunctionalTest,
                    testTask = testTask,
                    data = data.testFunctional(),
                    hasTestFixtures = data.testFixtures().isPresent,
                )
                logLifecycle(data, NAME) {
                    "Project '$path' runs the functional tests in '$TestFunctional' with TestKit"
                }
            }
    }

    private fun Project.configureGradlePlugin(data: HubdleKotlinGradlePlugin) {
        val gradlePlugin: GradlePluginDevelopmentExtension =
            extensions.getByType(GradlePluginDevelopmentExtension::class.java)
        gradlePlugin.website.set(hubdleValue(HubdleProperties.Pom.Url))
        gradlePlugin.vcsUrl.set(hubdleValue(HubdleProperties.Pom.ScmUrl))
        for (declaration: HubdleKotlinGradlePluginDeclaration in data.plugins().orNull.orEmpty()) {
            gradlePlugin.plugins.register(declaration.name().get()) { plugin: PluginDeclaration ->
                plugin.configure(declaration)
                logLifecycle(data, NAME) {
                    "Project '$path' declares the Gradle plugin '${plugin.id}' " +
                        "implemented by '${plugin.implementationClass}'"
                }
            }
        }
        val java: JavaPluginExtension = extensions.getByType(JavaPluginExtension::class.java)
        java.sourceSets
            .named { name: String -> name == TestIntegration }
            .configureEach { sourceSet: SourceSet -> gradlePlugin.testSourceSets.add(sourceSet) }
    }

    private fun PluginDeclaration.configure(declaration: HubdleKotlinGradlePluginDeclaration) {
        id = declaration.id().get()
        implementationClass = declaration.implementationClass().get()
        val displayName: String? = declaration.displayName().orNull
        if (displayName != null) this.displayName = displayName
        val description: String? = declaration.description().orNull
        if (description != null) this.description = description
        val tags: List<String>? = declaration.tags().orNull
        if (tags != null) this.tags.set(tags)
    }

    private fun Project.configureValidatePlugins(data: HubdleKotlinGradlePlugin) {
        tasks.withType(ValidatePlugins::class.java).configureEach { task: ValidatePlugins ->
            task.enableStricterValidation.set(true)
            logLifecycle(data, NAME) {
                "Project '$path' validates the plugins with the stricter validation"
            }
        }
    }

    private fun Project.configureExtendedGradle(data: HubdleKotlinGradlePlugin) {
        val java: JavaPluginExtension = extensions.getByType(JavaPluginExtension::class.java)
        val handler: DependencyHandler = dependencies
        java.sourceSets.configureEach { sourceSet: SourceSet ->
            val configuration: String = sourceSet.implementationConfigurationName
            when (sourceSet.name) {
                Main -> {
                    handler.add(configuration, handler.gradleApi())
                    handler.add(configuration, gradleKotlinDsl())
                    handler.add(configuration, "$GRADLE_EXTENSIONS:$JAVIERSC_GRADLE_EXTENSIONS")
                }
                in TEST_SOURCE_SETS -> {
                    handler.add(configuration, handler.gradleTestKit())
                    handler.add(
                        configuration,
                        "$GRADLE_TEST_EXTENSIONS:$JAVIERSC_GRADLE_EXTENSIONS",
                    )
                }
            }
        }
        logLifecycle(data, NAME) { "Project '$path' uses the extended Gradle dependencies" }
    }

    companion object {
        const val NAME: String = "gradlePlugin"
        const val PATH: String = "hubdle.kotlin.gradlePlugin"
        private const val JAVA_GRADLE_PLUGIN_ID: String = "java-gradle-plugin"
        private const val MAVEN_PUBLISH_PLUGIN_ID: String = "maven-publish"
        private const val GRADLE_EXTENSIONS: String = "com.javiersc.gradle:gradle-extensions"
        private const val GRADLE_TEST_EXTENSIONS: String =
            "com.javiersc.gradle:gradle-test-extensions"
        private val TEST_SOURCE_SETS: Set<String> =
            setOf(Test, TestFixtures, TestIntegration, FunctionalTest)
    }
}
