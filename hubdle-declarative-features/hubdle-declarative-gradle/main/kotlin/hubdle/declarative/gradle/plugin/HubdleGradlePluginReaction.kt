package hubdle.declarative.gradle.plugin

import hubdle.declarative.gradle.HubdleCatalogVersions.JAVIERSC_GRADLE_EXTENSIONS
import hubdle.declarative.gradle.dsl.HubdleGradlePlugin
import hubdle.declarative.gradle.dsl.HubdleGradlePluginDeclaration
import hubdle.declarative.gradle.isEffectivelyEnabled
import hubdle.declarative.gradle.testkit.HubdleGradleTestKitReaction.Companion.TEST_KIT_PLUGIN_ID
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
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.gradle.kotlin.dsl.gradleKotlinDsl
import org.gradle.plugin.devel.GradlePluginDevelopmentExtension
import org.gradle.plugin.devel.PluginDeclaration
import org.gradle.plugin.devel.tasks.ValidatePlugins

internal class HubdleGradlePluginReaction : Reaction<HubdleGradlePlugin, Project> {

    override fun on(data: HubdleGradlePlugin, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.pluginManager.apply(JAVA_GRADLE_PLUGIN_ID)
            project.pluginManager.apply(MAVEN_PUBLISH_PLUGIN_ID)
            project.pluginManager.apply(TEST_KIT_PLUGIN_ID)
            project.configureGradlePlugin(data)
            project.configureValidatePlugins(data)
            if (data.extendedGradle().get()) project.configureExtendedGradle(data)
        }
    }

    private fun Project.configureGradlePlugin(data: HubdleGradlePlugin) {
        val gradlePlugin: GradlePluginDevelopmentExtension =
            extensions.getByType(GradlePluginDevelopmentExtension::class.java)
        gradlePlugin.website.set(hubdleValue(HubdleProperties.Pom.Url))
        gradlePlugin.vcsUrl.set(hubdleValue(HubdleProperties.Pom.ScmUrl))
        for (declaration: HubdleGradlePluginDeclaration in data.plugins().orNull.orEmpty()) {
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

    private fun PluginDeclaration.configure(declaration: HubdleGradlePluginDeclaration) {
        id = declaration.id().get()
        implementationClass = declaration.implementationClass().get()
        val displayName: String? = declaration.displayName().orNull
        if (displayName != null) this.displayName = displayName
        val description: String? = declaration.description().orNull
        if (description != null) this.description = description
        val tags: List<String>? = declaration.tags().orNull
        if (tags != null) this.tags.set(tags)
    }

    private fun Project.configureValidatePlugins(data: HubdleGradlePlugin) {
        tasks.withType(ValidatePlugins::class.java).configureEach { task: ValidatePlugins ->
            task.enableStricterValidation.set(true)
            logLifecycle(data, NAME) {
                "Project '$path' validates the plugins with the stricter validation"
            }
        }
    }

    private fun Project.configureExtendedGradle(data: HubdleGradlePlugin) {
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
        const val NAME: String = "plugin"
        const val PATH: String = "hubdle.gradle.plugin"
        private const val JAVA_GRADLE_PLUGIN_ID: String = "java-gradle-plugin"
        private const val MAVEN_PUBLISH_PLUGIN_ID: String = "maven-publish"
        private const val GRADLE_EXTENSIONS: String = "com.javiersc.gradle:gradle-extensions"
        private const val GRADLE_TEST_EXTENSIONS: String =
            "com.javiersc.gradle:gradle-test-extensions"
        private val TEST_SOURCE_SETS: Set<String> =
            setOf(Test, TestFixtures, TestFunctional, TestIntegration, FunctionalTest)
    }
}
