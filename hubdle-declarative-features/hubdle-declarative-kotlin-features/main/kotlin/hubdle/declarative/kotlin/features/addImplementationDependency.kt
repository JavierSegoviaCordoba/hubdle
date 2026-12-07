package hubdle.declarative.kotlin.features

import com.android.build.api.dsl.AndroidSourceSet
import com.android.build.api.dsl.CommonExtension
import hubdle.platform.withKotlinSourceSets
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.jetbrains.kotlin.gradle.plugin.KotlinDependencyHandler
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

private val ANDROID_SOURCE_SETS_PLUGIN_IDS: List<String> =
    listOf("com.android.application", "com.android.library")

internal fun Project.addImplementationDependency(notation: Any, vararg sourceSets: String) {
    withKotlinSourceSets(*sourceSets) { sourceSet: KotlinSourceSet ->
        sourceSet.dependencies { handler: KotlinDependencyHandler ->
            handler.implementation(notation)
        }
    }
    for (pluginId: String in ANDROID_SOURCE_SETS_PLUGIN_IDS) {
        pluginManager.withPlugin(pluginId) { _: AppliedPlugin ->
            extensions
                .getByType(CommonExtension::class.java)
                .sourceSets
                .matching { sourceSet: AndroidSourceSet -> sourceSet.name in sourceSets }
                .configureEach { sourceSet: AndroidSourceSet ->
                    dependencies.add(sourceSet.implementationConfigurationName, notation)
                }
        }
    }
}
