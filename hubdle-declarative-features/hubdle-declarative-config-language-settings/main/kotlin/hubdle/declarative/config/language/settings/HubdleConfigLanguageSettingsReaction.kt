package hubdle.declarative.config.language.settings

import hubdle.declarative.config.language.settings.dsl.HubdleConfigLanguageSettings
import hubdle.declarative.config.language.settings.dsl.KnownOptIn
import hubdle.declarative.config.language.settings.dsl.OptIn
import hubdle.platform.logLifecycle
import hubdle.platform.withKotlin
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal class HubdleConfigLanguageSettingsReaction :
    Reaction<HubdleConfigLanguageSettings, Project> {

    override fun on(data: HubdleConfigLanguageSettings, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.configureOptIns(data)
        }
    }

    private fun Project.configureOptIns(data: HubdleConfigLanguageSettings) {
        val annotationNames: List<String> = data.optIn().orNull.orEmpty().map(OptIn::annotationName)
        for (annotationName: String in annotationNames) {
            logLifecycle(data, NAME) { "Project '$path' opts in to '$annotationName'" }
        }
        withKotlin { kotlin: KotlinProjectExtension ->
            kotlin.sourceSets.configureEach { sourceSet: KotlinSourceSet ->
                for (annotationName: String in annotationNames) {
                    sourceSet.languageSettings.optIn(annotationName)
                }
            }
            if (kotlin is KotlinAndroidProjectExtension) {
                kotlin.compilerOptions.optIn.addAll(annotationNames)
            }
        }
    }

    companion object {
        const val NAME: String = "languageSettings"
        const val PATH: String = "hubdle.config.languageSettings"
    }
}

private val OptIn.annotationName: String
    get() =
        when (this) {
            is OptIn.StringValue -> value()
            is KnownOptIn -> annotationName
        }

private val KnownOptIn.annotationName: String
    get() =
        when (this) {
            KnownOptIn.experimentalCompilerApi ->
                "org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi"
            KnownOptIn.experimentalComposeUiApi -> "androidx.compose.ui.ExperimentalComposeUiApi"
            KnownOptIn.experimentalContracts -> "kotlin.contracts.ExperimentalContracts"
            KnownOptIn.experimentalCoroutinesApi -> "kotlinx.coroutines.ExperimentalCoroutinesApi"
            KnownOptIn.experimentalFoundationApi ->
                "androidx.compose.foundation.ExperimentalFoundationApi"
            KnownOptIn.experimentalLayoutApi ->
                "androidx.compose.foundation.layout.ExperimentalLayoutApi"
            KnownOptIn.experimentalMaterial3Api ->
                "androidx.compose.material3.ExperimentalMaterial3Api"
            KnownOptIn.experimentalMaterial3WindowSizeClassApi ->
                "androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi"
            KnownOptIn.experimentalMetricApi -> "androidx.benchmark.macro.ExperimentalMetricApi"
            KnownOptIn.experimentalSerializationApi ->
                "kotlinx.serialization.ExperimentalSerializationApi"
            KnownOptIn.experimentalStdlibApi -> "kotlin.ExperimentalStdlibApi"
            KnownOptIn.experimentalTime -> "kotlin.time.ExperimentalTime"
            KnownOptIn.flowPreview -> "kotlinx.coroutines.FlowPreview"
            KnownOptIn.ktorInternalAPI -> "io.ktor.util.InternalAPI"
            KnownOptIn.requiresOptIn -> "kotlin.RequiresOptIn"
        }
