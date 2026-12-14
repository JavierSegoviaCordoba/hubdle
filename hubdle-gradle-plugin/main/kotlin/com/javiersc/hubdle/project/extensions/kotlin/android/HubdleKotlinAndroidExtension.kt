package com.javiersc.hubdle.project.extensions.kotlin.android

import com.javiersc.gradle.properties.extensions.getBooleanProperty
import com.javiersc.hubdle.project.extensions.HubdleDslMarker
import com.javiersc.hubdle.project.extensions._internal.allKotlinSrcDirs
import com.javiersc.hubdle.project.extensions._internal.getHubdleExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleConfigurableExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleEnableableExtension
import com.javiersc.hubdle.project.extensions.apis.enableAndExecute
import com.javiersc.hubdle.project.extensions.kotlin.android.application.HubdleKotlinAndroidApplicationExtension
import com.javiersc.hubdle.project.extensions.kotlin.android.application.hubdleAndroidApplication
import com.javiersc.hubdle.project.extensions.kotlin.android.features.HubdleKotlinAndroidFeaturesExtension
import com.javiersc.hubdle.project.extensions.kotlin.android.library.HubdleKotlinAndroidLibraryExtension
import com.javiersc.hubdle.project.extensions.kotlin.android.library.hubdleAndroidLibrary
import com.javiersc.hubdle.project.extensions.kotlin.hubdleKotlin
import com.javiersc.kotlin.stdlib.remove
import java.io.File
import javax.inject.Inject
import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider

// TODO: transform into `HubdleConfigurableExtension`
@HubdleDslMarker
public open class HubdleKotlinAndroidExtension @Inject constructor(project: Project) :
    HubdleEnableableExtension(project) {

    override val isEnabled: Property<Boolean> = property { false }

    override val requiredExtensions: Set<HubdleEnableableExtension>
        get() = setOf(hubdleKotlin)

    public val namespace: Property<String> = convention { project.calculateAndroidNamespace() }

    public val minSdk: Property<Int> = property { 24 }

    public val compileSdk: Property<Int> = property { DEFAULT_COMPILE_SDK }

    /**
     * The minor version of the compile SDK. It is `1` with the default [compileSdk], so Android
     * 37.1, as the AndroidX libraries of the Hubdle catalog, as Compose, need it, and none with any
     * other [compileSdk].
     */
    public val compileSdkMinor: Property<Int> = convention {
        compileSdk.map { sdk ->
            if (sdk == DEFAULT_COMPILE_SDK) DEFAULT_COMPILE_SDK_MINOR else null
        }
    }

    public val targetSdk: Property<Int> = property { DEFAULT_COMPILE_SDK }

    public val features: HubdleKotlinAndroidFeaturesExtension
        get() = getHubdleExtension()

    @HubdleDslMarker
    public fun features(action: Action<HubdleKotlinAndroidFeaturesExtension> = Action {}) {
        features.enableAndExecute(action)
    }

    public val application: HubdleKotlinAndroidApplicationExtension
        get() = getHubdleExtension()

    @HubdleDslMarker
    public fun application(action: Action<HubdleKotlinAndroidApplicationExtension> = Action {}) {
        application.enableAndExecute(action)
    }

    public val library: HubdleKotlinAndroidLibraryExtension
        get() = getHubdleExtension()

    @HubdleDslMarker
    public fun library(action: Action<HubdleKotlinAndroidLibraryExtension> = Action {}) {
        library.enableAndExecute(action)
    }

    public object Android {
        public const val namespace: String = "android.namespace"
        public const val namespaceUseProject: String = "android.namespace.use.project"
        public const val namespaceUseKotlinFile: String = "android.namespace.use.kotlinFile"
    }

    private fun Project.calculateAndroidNamespace(): Provider<String> =
        when {
            getBooleanProperty(Android.namespaceUseProject).orNull == true -> {
                calculateAndroidNamespaceWithProject()
            }
            getBooleanProperty(Android.namespaceUseKotlinFile).orNull == true -> {
                calculateAndroidNamespaceWithKotlinFile()
            }
            else -> calculateAndroidNamespaceWithProject()
        }

    private fun Project.calculateAndroidNamespaceWithProject(): Provider<String> = provider {
        val sanitizedProjectGroup = group.toString().sanitize()
        val sanitizedProjectName = name.sanitize()
        val splitByDot = "$sanitizedProjectGroup.$sanitizedProjectName".split(".")
        splitByDot.reduce { acc, current ->
            if (acc.split(".").lastOrNull() == current) acc else "$acc.$current"
        }
    }

    private fun Project.calculateAndroidNamespaceWithKotlinFile(): Provider<String> = provider {
        allKotlinSrcDirs
            .get()
            .firstOrNull { it.path.endsWith("main${File.separator}kotlin") }
            ?.walkTopDown()
            ?.onEnter { parentFile ->
                parentFile.listFiles().orEmpty().firstOrNull { it.extension == "kt" } == null
            }
            ?.flatMap { it.listFiles().orEmpty().toList() }
            ?.firstOrNull { it.listFiles().orEmpty().any { it.extension == "kt" } }
            ?.listFiles()
            ?.firstOrNull { it.extension == "kt" }
            ?.readLines()
            ?.firstOrNull { it.startsWith("package ") }
            ?.remove("package ")
    }

    private fun String.sanitize(): String =
        replace(Regex("""\d+"""), "")
            .replace(File.separator, ".")
            .replace("--", ".")
            .replace("-", ".")
            .replace("__", ".")
            .replace("_", ".")
            .replace("..", ".")
            .remove(" ")
            .dropLastWhile { !it.isLetter() }
}

internal const val DEFAULT_COMPILE_SDK: Int = 37

internal const val DEFAULT_COMPILE_SDK_MINOR: Int = 1

internal val HubdleEnableableExtension.hubdleAndroid: HubdleKotlinAndroidExtension
    get() = getHubdleExtension()

internal val Project.hubdleAndroid: HubdleKotlinAndroidExtension
    get() = getHubdleExtension()

internal val HubdleEnableableExtension.hubdleAndroidAny: Set<HubdleConfigurableExtension>
    get() = setOf(hubdleAndroidApplication, hubdleAndroidLibrary)

internal val Project.hubdleAndroidAny: Set<HubdleConfigurableExtension>
    get() = setOf(hubdleAndroidApplication, hubdleAndroidLibrary)
