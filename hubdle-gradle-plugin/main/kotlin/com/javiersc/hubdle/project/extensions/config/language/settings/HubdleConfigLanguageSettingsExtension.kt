package com.javiersc.hubdle.project.extensions.config.language.settings

import com.javiersc.hubdle.project.extensions.HubdleDslMarker
import com.javiersc.hubdle.project.extensions._internal.kotlinSourceSetsOrNull
import com.javiersc.hubdle.project.extensions._internal.withKotlin
import com.javiersc.hubdle.project.extensions._internal.withKotlinAndroid
import com.javiersc.hubdle.project.extensions.apis.HubdleEnableableExtension
import com.javiersc.hubdle.project.extensions.config.hubdleConfig
import com.javiersc.hubdle.project.extensions.kotlin.hubdleKotlinAny
import com.javiersc.hubdle.project.extensions.kotlin.hubdleKotlinCompilerDevKitAny
import javax.inject.Inject
import org.gradle.api.Action
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.gradle.kotlin.dsl.findByType
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.internal.config.LanguageFeature
import org.jetbrains.kotlin.gradle.plugin.LanguageSettingsBuilder

public open class HubdleConfigLanguageSettingsExtension @Inject constructor(project: Project) :
    HubdleEnableableExtension(project) {

    override val isEnabled: Property<Boolean> = property { false }

    override val oneOfExtensions: Set<HubdleEnableableExtension>
        get() = hubdleKotlinAny + hubdleKotlinCompilerDevKitAny

    override val requiredExtensions: Set<HubdleEnableableExtension>
        get() = setOf(hubdleConfig)

    @HubdleDslMarker
    public fun experimentalCompilerApi() {
        optIn("org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi")
    }

    @HubdleDslMarker
    public fun experimentalComposeUiApi() {
        optIn("androidx.compose.ui.ExperimentalComposeUiApi")
    }

    @HubdleDslMarker
    public fun experimentalContracts() {
        optIn("kotlin.contracts.ExperimentalContracts")
    }

    @HubdleDslMarker
    public fun experimentalCoroutinesApi() {
        optIn("kotlinx.coroutines.ExperimentalCoroutinesApi")
    }

    @HubdleDslMarker
    public fun experimentalFoundationApi() {
        optIn("androidx.compose.foundation.ExperimentalFoundationApi")
    }

    @HubdleDslMarker
    public fun experimentalMaterial3Api() {
        optIn("androidx.compose.material3.ExperimentalMaterial3Api")
    }

    @HubdleDslMarker
    public fun experimentalMaterial3WindowSizeClassApi() {
        optIn("androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi")
    }

    @HubdleDslMarker
    public fun experimentalMetricApi() {
        optIn("androidx.benchmark.macro.ExperimentalMetricApi")
    }

    @HubdleDslMarker
    public fun experimentalLayoutApi() {
        optIn("androidx.compose.foundation.layout.ExperimentalLayoutApi")
    }

    @HubdleDslMarker
    public fun experimentalSerializationApi() {
        optIn("kotlinx.serialization.ExperimentalSerializationApi")
    }

    @HubdleDslMarker
    public fun experimentalStdlibApi() {
        optIn("kotlin.ExperimentalStdlibApi")
    }

    @HubdleDslMarker
    public fun experimentalTime() {
        optIn("kotlin.time.ExperimentalTime")
    }

    @HubdleDslMarker
    public fun flowPreview() {
        optIn("kotlinx.coroutines.FlowPreview")
    }

    @HubdleDslMarker
    public fun ktorInternalAPI() {
        optIn("io.ktor.util.InternalAPI")
    }

    @HubdleDslMarker
    public fun requiresOptIn() {
        optIn("kotlin.RequiresOptIn")
    }

    @HubdleDslMarker
    public fun optIn(annotationName: String) {
        lazyConfigurable {
            project.kotlinSourceSetsOrNull?.configureEach { set ->
                set.languageSettings.optIn(annotationName)
            }
            project.withKotlinAndroid { compilerOptions.optIn.add(annotationName) }
        }
    }

    @HubdleDslMarker
    public fun optIn(vararg annotationNames: String) {
        for (annotationName in annotationNames) optIn(annotationName)
    }

    /**
     * Configures the language settings of every Kotlin source set.
     *
     * The Android application and library projects haven't got Kotlin source sets, as the Android
     * Gradle plugin built-in Kotlin doesn't allow them, so they fail: use [optIn] or the Kotlin
     * compiler options, `kotlin { compilerOptions { ... } }`, instead.
     */
    @HubdleDslMarker
    public fun languageSettings(action: Action<LanguageSettingsBuilder> = Action {}) {
        lazyConfigurable {
            project.withKotlinAndroid {
                throw GradleException(
                    "`languageSettings { }` configures the Kotlin source sets, which Android " +
                        "projects haven't got with the Android Gradle plugin built-in Kotlin. " +
                        "Use `optIn(...)` or `kotlin { compilerOptions { ... } }` instead."
                )
            }
            project.kotlinSourceSetsOrNull?.configureEach { set -> set.languageSettings(action) }
        }
    }

    @HubdleDslMarker
    public fun enableLanguageFeatures(vararg languageFeature: LanguageFeature) {
        lazyConfigurable {
            for (feature in languageFeature) {
                project.enableLanguageFeature(feature.freeCompilerArgName)
            }
        }
    }
}

private val LanguageFeature.freeCompilerArgName: String
    get() = this.presentableName.replace(" ", "-")

private fun Project.enableLanguageFeature(name: String) {
    withKotlin {
        (extensions.findByType<KotlinAndroidExtension>()?.compilerOptions
                ?: extensions.findByType<KotlinJvmExtension>()?.compilerOptions
                ?: extensions.findByType<KotlinMultiplatformExtension>()?.compilerOptions)
            ?.apply { freeCompilerArgs.add("-X$name") }
    }
}

internal val HubdleEnableableExtension.hubdleLanguageSettings: HubdleConfigLanguageSettingsExtension
    get() = hubdleConfig.languageSettings
