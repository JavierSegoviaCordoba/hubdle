package hubdle.declarative.kotlin.features.coroutines

import hubdle.declarative.kotlin.features.HubdleCatalogVersions.JETBRAINS_KOTLINX_COROUTINES
import hubdle.declarative.kotlin.features.addImplementationDependency
import hubdle.declarative.kotlin.features.dsl.HubdleKotlinFeaturesCoroutines
import hubdle.declarative.kotlin.features.withAndroid
import hubdle.platform.KotlinSourceSetNames.AndroidMain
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
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinFeaturesCoroutinesReaction :
    Reaction<HubdleKotlinFeaturesCoroutines, Project> {

    override fun on(data: HubdleKotlinFeaturesCoroutines, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.addImplementationDependency(COROUTINES_CORE, Main, CommonMain)
            project.addImplementationDependency(
                COROUTINES_TEST,
                Test,
                CommonTest,
                TestFunctional,
                FunctionalTest,
                TestIntegration,
                TestFixtures,
            )
            project.withAndroid {
                project.addImplementationDependency(COROUTINES_ANDROID, Main, AndroidMain)
            }
        }
    }

    companion object {
        const val NAME: String = "coroutines"
        const val PATH: String = "hubdle.kotlin.features.coroutines"
        private const val COROUTINES: String = "org.jetbrains.kotlinx:kotlinx-coroutines"
        private const val COROUTINES_ANDROID: String =
            "$COROUTINES-android:$JETBRAINS_KOTLINX_COROUTINES"
        private const val COROUTINES_CORE: String = "$COROUTINES-core:$JETBRAINS_KOTLINX_COROUTINES"
        private const val COROUTINES_TEST: String = "$COROUTINES-test:$JETBRAINS_KOTLINX_COROUTINES"
    }
}
