package hubdle.declarative.kotlin.features.kotest

import hubdle.declarative.kotlin.features.HubdleCatalogVersions.KOTEST_ASSERTIONS_CORE
import hubdle.declarative.kotlin.features.addImplementationDependency
import hubdle.declarative.kotlin.features.dsl.HubdleKotlinFeaturesKotest
import hubdle.platform.KotlinSourceSetNames.CommonTest
import hubdle.platform.KotlinSourceSetNames.FunctionalTest
import hubdle.platform.KotlinSourceSetNames.Test
import hubdle.platform.KotlinSourceSetNames.TestFixtures
import hubdle.platform.KotlinSourceSetNames.TestFunctional
import hubdle.platform.KotlinSourceSetNames.TestIntegration
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinFeaturesKotestReaction : Reaction<HubdleKotlinFeaturesKotest, Project> {

    override fun on(data: HubdleKotlinFeaturesKotest, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.addImplementationDependency(
                KOTEST_ASSERTIONS,
                Test,
                CommonTest,
                TestFunctional,
                FunctionalTest,
                TestIntegration,
                TestFixtures,
            )
        }
    }

    companion object {
        const val NAME: String = "kotest"
        const val PATH: String = "hubdle.kotlin.features.kotest"
        private const val KOTEST_ASSERTIONS: String =
            "io.kotest:kotest-assertions-core:$KOTEST_ASSERTIONS_CORE"
    }
}
