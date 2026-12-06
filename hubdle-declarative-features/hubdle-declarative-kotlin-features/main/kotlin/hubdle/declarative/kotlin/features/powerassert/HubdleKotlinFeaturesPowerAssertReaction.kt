package hubdle.declarative.kotlin.features.powerassert

import hubdle.declarative.kotlin.features.dsl.HubdleKotlinFeaturesPowerAssert
import hubdle.platform.logLifecycle
import hubdle.platform.withKotlin
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinSingleTargetExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinCompilation
import org.jetbrains.kotlin.gradle.plugin.KotlinDependencyHandler
import org.jetbrains.kotlin.gradle.plugin.KotlinTarget
import org.jetbrains.kotlin.powerassert.gradle.PowerAssertCompilationFilter
import org.jetbrains.kotlin.powerassert.gradle.PowerAssertGradleExtension

internal class HubdleKotlinFeaturesPowerAssertReaction :
    Reaction<HubdleKotlinFeaturesPowerAssert, Project> {

    override fun on(data: HubdleKotlinFeaturesPowerAssert, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val functions: List<String> = data.functions().orNull ?: DEFAULT_FUNCTIONS
            val includedSourceSets: List<String> = data.includedSourceSets().orNull.orEmpty()
            val filter: PowerAssertCompilationFilter =
                SourceSetsCompilationFilter(includedSourceSets)
            project.withKotlin { kotlin: KotlinProjectExtension ->
                project.pluginManager.apply(POWER_ASSERT_PLUGIN_ID)
                project.configurePowerAssert(functions, filter)
                kotlin.withCompilations { compilation: KotlinCompilation<*> ->
                    if (filter.check(compilation)) compilation.addRuntimeDependency(kotlin)
                }
            }
        }
    }

    @OptIn(ExperimentalKotlinGradlePluginApi::class)
    private fun Project.configurePowerAssert(
        functions: List<String>,
        filter: PowerAssertCompilationFilter,
    ) {
        extensions.configure(PowerAssertGradleExtension::class.java) {
            powerAssert: PowerAssertGradleExtension ->
            powerAssert.addRuntimeDependency.set(false)
            powerAssert.functions.set(functions)
            powerAssert.compilationFilter.set(filter)
        }
    }

    private fun KotlinProjectExtension.withCompilations(action: (KotlinCompilation<*>) -> Unit) {
        when (this) {
            is KotlinSingleTargetExtension<*> -> target.compilations.configureEach(action)
            is KotlinMultiplatformExtension ->
                targets.configureEach { target: KotlinTarget ->
                    target.compilations.configureEach(action)
                }
        }
    }

    private fun KotlinCompilation<*>.addRuntimeDependency(kotlin: KotlinProjectExtension) {
        defaultSourceSet.dependencies { handler: KotlinDependencyHandler ->
            handler.implementation(
                handler.kotlin(POWER_ASSERT_RUNTIME, kotlin.coreLibrariesVersion)
            )
        }
    }

    companion object {
        const val NAME: String = "powerAssert"
        const val PATH: String = "hubdle.kotlin.features.powerAssert"
        private const val POWER_ASSERT_PLUGIN_ID: String =
            "org.jetbrains.kotlin.plugin.power-assert"
        private const val POWER_ASSERT_RUNTIME: String = "power-assert-runtime"
        private val DEFAULT_FUNCTIONS: List<String> =
            listOf(
                "com.javiersc.kotlin.test.assertContains",
                "com.javiersc.kotlin.test.assertCount",
                "com.javiersc.kotlin.test.assertDirectory",
                "com.javiersc.kotlin.test.assertGreaterThan",
                "com.javiersc.kotlin.test.assertFile",
                "com.javiersc.kotlin.test.assertIs",
                "com.javiersc.kotlin.test.assertIsNot",
                "com.javiersc.kotlin.test.assertLessThan",
                "com.javiersc.kotlin.test.assertNotBlank",
                "com.javiersc.kotlin.test.assertNotEmpty",
                "com.javiersc.kotlin.test.assertSize",
                "kotlin.assert",
                "kotlin.check",
                "kotlin.checkNotNull",
                "kotlin.require",
                "kotlin.requireNotNull",
                "kotlin.test.assertContains",
                "kotlin.test.assertContentEquals",
                "kotlin.test.assertEquals",
                "kotlin.test.assertNotEquals",
                "kotlin.test.assertFails",
                "kotlin.test.assertFailsWith",
                "kotlin.test.assertFalse",
                "kotlin.test.assertIs",
                "kotlin.test.assertIsNot",
                "kotlin.test.assertNotNull",
                "kotlin.test.assertNotSame",
                "kotlin.test.assertNull",
                "kotlin.test.assertSame",
                "kotlin.test.assertTrue",
                "kotlin.test.expect",
            )
    }
}

private class SourceSetsCompilationFilter(private val includedSourceSets: List<String>) :
    PowerAssertCompilationFilter {

    override fun check(compilation: KotlinCompilation<*>): Boolean {
        val sourceSet: String = compilation.defaultSourceSet.name
        return if (includedSourceSets.isEmpty()) sourceSet.isKotlinTest
        else sourceSet in includedSourceSets
    }
}

private val String.isKotlinTest: Boolean
    get() = startsWith(TEST) || endsWith(TEST.replaceFirstChar(Char::uppercaseChar))

private const val TEST: String = "test"
