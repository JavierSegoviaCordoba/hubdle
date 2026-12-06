package hubdle.declarative.kotlin.multiplatform

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformAndroid
import hubdle.platform.androidNamespace
import hubdle.platform.configureDependencies
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinDependencyHandler
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal class HubdleKotlinMultiplatformAndroidReaction :
    Reaction<HubdleKotlinMultiplatformAndroid, Project> {

    override fun on(
        data: HubdleKotlinMultiplatformAndroid,
        project: Project,
        scope: ReactionScope,
    ) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            project.withKotlinMultiplatform { kotlin: KotlinMultiplatformExtension ->
                project.pluginManager.apply(ANDROID_KOTLIN_MULTIPLATFORM_LIBRARY_PLUGIN_ID)
                val android: KotlinMultiplatformAndroidLibraryTarget =
                    kotlin.extensions.getByType(KotlinMultiplatformAndroidLibraryTarget::class.java)
                android.namespace = data.namespace().orElse(project.androidNamespace()).get()
                android.minSdk = data.minSdk().get()
                android.compileSdk = data.compileSdk().get()
                android.withHostTest {}
                kotlin.sourceSets.named(ANDROID_MAIN).configure { sourceSet: KotlinSourceSet ->
                    sourceSet.configureDependencies(data.main())
                }
                kotlin.sourceSets.named(ANDROID_HOST_TEST).configure { sourceSet: KotlinSourceSet ->
                    sourceSet.dependencies { handler: KotlinDependencyHandler ->
                        handler.implementation(KOTLIN_TEST_JUNIT)
                    }
                    sourceSet.configureDependencies(data.test())
                }
            }
        }
    }

    companion object {
        const val NAME: String = "android"
        const val PATH: String = "hubdle.kotlin.multiplatform.android"
        private const val ANDROID_KOTLIN_MULTIPLATFORM_LIBRARY_PLUGIN_ID: String =
            "com.android.kotlin.multiplatform.library"
        private const val ANDROID_MAIN: String = "androidMain"
        private const val ANDROID_HOST_TEST: String = "androidHostTest"
        private const val KOTLIN_TEST_JUNIT: String = "org.jetbrains.kotlin:kotlin-test-junit"
    }
}
