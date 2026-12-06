package hubdle.declarative.kotlin.jvm

import hubdle.declarative.kotlin.jvm.HubdleKotlinJvmReaction.Companion.KOTLIN_TEST
import hubdle.declarative.kotlin.jvm.dsl.HubdleKotlinJvmSourceSet
import hubdle.platform.configureDependencies
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSet.MAIN_SOURCE_SET_NAME
import org.gradle.api.tasks.SourceSet.TEST_SOURCE_SET_NAME
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.tasks.testing.Test
import org.gradle.api.tasks.testing.TestFrameworkOptions
import org.gradle.api.tasks.testing.junitplatform.JUnitPlatformOptions
import org.gradle.api.tasks.testing.testng.TestNGOptions
import org.gradle.language.base.plugins.LifecycleBasePlugin.VERIFICATION_GROUP
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinCompilation
import org.jetbrains.kotlin.gradle.plugin.KotlinDependencyHandler
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal fun Project.configureTestSourceSet(
    name: String,
    taskName: String,
    data: Provider<HubdleKotlinJvmSourceSet>,
    hasTestFixtures: Boolean,
) {
    if (!data.isPresent) return
    val java: JavaPluginExtension = extensions.getByType(JavaPluginExtension::class.java)
    val sourceSet: SourceSet = java.sourceSets.maybeCreate(name)
    val testTask: TaskProvider<Test> =
        tasks.register(taskName, Test::class.java) { task: Test ->
            task.group = VERIFICATION_GROUP
            task.testClassesDirs = sourceSet.output.classesDirs
            task.classpath = sourceSet.runtimeClasspath
            task.mustRunAfter(
                tasks.named { testTaskName: String -> testTaskName == TEST_SOURCE_SET_NAME }
            )
        }
    configureTestCompilation(name, testTask, data, hasTestFixtures)
}

internal fun Project.configureTestKitFunctionalTest(
    data: Provider<HubdleKotlinJvmSourceSet>,
    hasTestFixtures: Boolean,
) {
    val java: JavaPluginExtension = extensions.getByType(JavaPluginExtension::class.java)
    java.sourceSets
        .named { name: String -> name == FUNCTIONAL_TEST }
        .configureEach { _: SourceSet ->
            val testTask: TaskProvider<Test> = tasks.named(FUNCTIONAL_TEST, Test::class.java)
            configureTestCompilation(FUNCTIONAL_TEST, testTask, data, hasTestFixtures)
        }
}

private fun Project.configureTestCompilation(
    name: String,
    testTask: TaskProvider<Test>,
    data: Provider<HubdleKotlinJvmSourceSet>,
    hasTestFixtures: Boolean,
) {
    val kotlin: KotlinJvmProjectExtension =
        extensions.getByType(KotlinJvmProjectExtension::class.java)
    kotlin.target.compilations.named(name).configure { compilation: KotlinCompilation<*> ->
        compilation.associateWith(kotlin.target.compilations.getByName(MAIN_SOURCE_SET_NAME))
        if (hasTestFixtures) {
            compilation.associateWith(kotlin.target.compilations.getByName(TEST_FIXTURES))
        }
    }
    kotlin.sourceSets.named(name).configure { kotlinSourceSet: KotlinSourceSet ->
        kotlinSourceSet.dependencies { handler: KotlinDependencyHandler ->
            handler.implementation(project)
            if (hasTestFixtures) handler.implementation(dependencies.testFixtures(project))
            handler.implementation(KOTLIN_TEST)
            handler.implementation(
                testTask.map { task: Test ->
                    val framework: String = task.options.kotlinTestFramework
                    "$KOTLIN_TEST-$framework:${kotlin.coreLibrariesVersion}"
                }
            )
        }
        kotlinSourceSet.configureDependencies(data)
    }
}

internal const val FUNCTIONAL_TEST: String = "functionalTest"

internal const val TEST_KIT_PLUGIN_ID: String = "com.autonomousapps.testkit"

private val TestFrameworkOptions.kotlinTestFramework: String
    get() =
        when (this) {
            is JUnitPlatformOptions -> "junit5"
            is TestNGOptions -> "testng"
            else -> "junit"
        }
