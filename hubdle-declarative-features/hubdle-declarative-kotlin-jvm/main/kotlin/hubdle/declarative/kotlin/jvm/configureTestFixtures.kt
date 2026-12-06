package hubdle.declarative.kotlin.jvm

import hubdle.declarative.kotlin.jvm.dsl.HubdleKotlinJvmSourceSet
import hubdle.platform.configureDependencies
import org.gradle.api.Project
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.SourceSet
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinCompilation
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal const val TEST_FIXTURES: String = "testFixtures"

private const val JAVA_TEST_FIXTURES_PLUGIN_ID: String = "java-test-fixtures"

internal fun Project.configureTestFixtures(data: Provider<HubdleKotlinJvmSourceSet>) {
    if (!data.isPresent) return
    pluginManager.apply(JAVA_TEST_FIXTURES_PLUGIN_ID)
    val kotlin: KotlinJvmProjectExtension =
        extensions.getByType(KotlinJvmProjectExtension::class.java)
    val main: KotlinCompilation<*> =
        kotlin.target.compilations.getByName(SourceSet.MAIN_SOURCE_SET_NAME)
    kotlin.target.compilations.named(TEST_FIXTURES).configure { compilation: KotlinCompilation<*> ->
        compilation.associateWith(main)
    }
    kotlin.sourceSets.named(TEST_FIXTURES).configure { sourceSet: KotlinSourceSet ->
        sourceSet.configureDependencies(data)
    }
}
