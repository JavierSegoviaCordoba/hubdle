package hubdle.declarative.kotlin.jvm

import hubdle.declarative.kotlin.jvm.dsl.HubdleKotlinJvmSourceSet
import hubdle.platform.configureDependencies
import org.gradle.api.Project
import org.gradle.api.file.Directory
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.SourceSet
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

public fun Project.configureKotlinJvm(
    main: Provider<HubdleKotlinJvmSourceSet>,
    test: Provider<HubdleKotlinJvmSourceSet>,
    testFixtures: Provider<HubdleKotlinJvmSourceSet>,
    testIntegration: Provider<HubdleKotlinJvmSourceSet>,
    sourceSetDirectories: Map<String, String>,
) {
    pluginManager.apply(KOTLIN_JVM_PLUGIN_ID)
    configureSourceSets(sourceSetDirectories)
    configureTestDependencies()
    configureSourceSetDependencies(main = main, test = test)
    configureTestFixtures(testFixtures)
    configureTestSourceSet(
        name = TEST_INTEGRATION,
        taskName = INTEGRATION_TEST,
        data = testIntegration,
        hasTestFixtures = testFixtures.isPresent,
    )
}

private fun Project.configureSourceSets(sourceSetDirectories: Map<String, String>) {
    val java: JavaPluginExtension = extensions.getByType(JavaPluginExtension::class.java)
    java.sourceSets.configureEach { sourceSet: SourceSet ->
        val directory: String = sourceSetDirectories[sourceSet.name] ?: sourceSet.name
        sourceSet.java.setSrcDirs(sourceDirectories(directory, JAVA))
        sourceSet.resources.setSrcDirs(sourceDirectories(directory, RESOURCES))
    }
    val kotlin: KotlinJvmProjectExtension =
        extensions.getByType(KotlinJvmProjectExtension::class.java)
    kotlin.sourceSets.configureEach { sourceSet: KotlinSourceSet ->
        val directory: String = sourceSetDirectories[sourceSet.name] ?: sourceSet.name
        sourceSet.kotlin.setSrcDirs(sourceDirectories(directory, KOTLIN))
        sourceSet.resources.setSrcDirs(sourceDirectories(directory, RESOURCES))
    }
}

private fun Project.sourceDirectories(directory: String, type: String): List<Provider<Directory>> =
    listOf(
        provider { layout.projectDirectory.dir("$directory/$type") },
        layout.buildDirectory.dir("$GENERATED/$directory/$type"),
    )

private fun Project.configureTestDependencies() {
    val kotlin: KotlinJvmProjectExtension =
        extensions.getByType(KotlinJvmProjectExtension::class.java)
    kotlin.sourceSets.named(SourceSet.TEST_SOURCE_SET_NAME).configure { sourceSet: KotlinSourceSet
        ->
        dependencies.add(sourceSet.implementationConfigurationName, KOTLIN_TEST)
    }
}

private fun Project.configureSourceSetDependencies(
    main: Provider<HubdleKotlinJvmSourceSet>,
    test: Provider<HubdleKotlinJvmSourceSet>,
) {
    val kotlin: KotlinJvmProjectExtension =
        extensions.getByType(KotlinJvmProjectExtension::class.java)
    kotlin.sourceSets.named(SourceSet.MAIN_SOURCE_SET_NAME).configure { sourceSet: KotlinSourceSet
        ->
        sourceSet.configureDependencies(main)
    }
    kotlin.sourceSets.named(SourceSet.TEST_SOURCE_SET_NAME).configure { sourceSet: KotlinSourceSet
        ->
        sourceSet.configureDependencies(test)
    }
}

internal const val KOTLIN_TEST: String = "org.jetbrains.kotlin:kotlin-test"

internal const val KOTLIN_JVM_PLUGIN_ID: String = "org.jetbrains.kotlin.jvm"
private const val TEST_INTEGRATION: String = "testIntegration"
private const val INTEGRATION_TEST: String = "integrationTest"
private const val GENERATED: String = "generated"
private const val JAVA: String = "java"
private const val KOTLIN: String = "kotlin"
private const val RESOURCES: String = "resources"
