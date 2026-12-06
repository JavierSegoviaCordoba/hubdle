package hubdle.declarative.kotlin.features.extended.stdlib

import hubdle.declarative.kotlin.features.HubdleCatalogVersions.JAVIERSC_KOTLIN
import hubdle.declarative.kotlin.features.addImplementationDependency
import hubdle.declarative.kotlin.features.dsl.HubdleKotlinFeaturesExtendedStdlib
import hubdle.platform.KotlinSourceSetNames.CommonMain
import hubdle.platform.KotlinSourceSetNames.CommonTest
import hubdle.platform.KotlinSourceSetNames.FunctionalTest
import hubdle.platform.KotlinSourceSetNames.Main
import hubdle.platform.KotlinSourceSetNames.Test
import hubdle.platform.KotlinSourceSetNames.TestFixtures
import hubdle.platform.KotlinSourceSetNames.TestFunctional
import hubdle.platform.KotlinSourceSetNames.TestIntegration
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.TaskCollection
import org.gradle.api.tasks.testing.Test as TestTask
import org.gradle.api.tasks.testing.TestFrameworkOptions
import org.gradle.api.tasks.testing.junitplatform.JUnitPlatformOptions
import org.gradle.api.tasks.testing.testng.TestNGOptions
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinFeaturesExtendedStdlibReaction :
    Reaction<HubdleKotlinFeaturesExtendedStdlib, Project> {

    override fun on(
        data: HubdleKotlinFeaturesExtendedStdlib,
        project: Project,
        scope: ReactionScope,
    ) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.addImplementationDependency(
                STDLIB,
                CommonMain,
                CommonTest,
                Main,
                Test,
                TestFixtures,
                TestFunctional,
                FunctionalTest,
                TestIntegration,
            )
            project.addImplementationDependency(
                TEST,
                CommonTest,
                Test,
                TestFixtures,
                TestFunctional,
                FunctionalTest,
                TestIntegration,
            )
            project.addImplementationDependency(
                project.testFrameworkDependency(),
                Test,
                TestFixtures,
                TestFunctional,
                FunctionalTest,
                TestIntegration,
            )
        }
    }

    private fun Project.testFrameworkDependency(): Provider<String> = provider {
        val testTasks: TaskCollection<TestTask> = tasks.withType(TestTask::class.java)
        val testTaskName: String? =
            testTasks.names.firstOrNull { name: String -> name == Test }
                ?: testTasks.names.firstOrNull()
        val options: TestFrameworkOptions? = testTaskName?.let { name: String ->
            testTasks.named(name).get().options
        }
        val framework: String =
            when (options) {
                is JUnitPlatformOptions -> "junit5"
                is TestNGOptions -> "testng"
                else -> "junit"
            }
        "$TEST_MODULE-$framework:$JAVIERSC_KOTLIN"
    }

    companion object {
        const val NAME: String = "extendedStdlib"
        const val PATH: String = "hubdle.kotlin.features.extendedStdlib"
        private const val STDLIB: String = "com.javiersc.kotlin:kotlin-stdlib:$JAVIERSC_KOTLIN"
        private const val TEST_MODULE: String = "com.javiersc.kotlin:kotlin-test"
        private const val TEST: String = "$TEST_MODULE:$JAVIERSC_KOTLIN"
    }
}
