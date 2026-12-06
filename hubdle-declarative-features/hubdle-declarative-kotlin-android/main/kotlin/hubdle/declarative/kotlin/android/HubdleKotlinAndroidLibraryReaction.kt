package hubdle.declarative.kotlin.android

import com.android.build.api.dsl.AndroidSourceDirectorySet
import com.android.build.api.dsl.AndroidSourceSet
import com.android.build.api.dsl.LibraryExtension
import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroid
import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroidLibrary
import hubdle.platform.DependencyConfigurations
import hubdle.platform.androidNamespace
import hubdle.platform.configureDependencies
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinAndroidLibraryReaction : Reaction<HubdleKotlinAndroidLibrary, Project> {

    override fun on(data: HubdleKotlinAndroidLibrary, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val android: HubdleKotlinAndroid =
                scope.ancestor(HubdleKotlinAndroid::class.java).orElseThrow()
            project.pluginManager.apply(ANDROID_LIBRARY_PLUGIN_ID)
            val library: LibraryExtension =
                project.extensions.getByType(LibraryExtension::class.java)
            library.namespace = android.namespace().orElse(project.androidNamespace()).get()
            library.compileSdk = android.compileSdk().get()
            library.defaultConfig.minSdk = android.minSdk().get()
            library.sourceSets.configureEach { sourceSet: AndroidSourceSet ->
                project.configureSourceSet(sourceSet)
            }
            project.configureSourceSetDependencies(library, data)
        }
    }

    private fun Project.configureSourceSet(sourceSet: AndroidSourceSet) {
        val name: String = sourceSet.name
        setDirectories(sourceSet.assets, name, ASSETS)
        setDirectories(sourceSet.java, name, JAVA)
        setDirectories(sourceSet.kotlin, name, KOTLIN)
        setDirectories(sourceSet.res, name, RES)
        setDirectories(sourceSet.resources, name, RESOURCES)
        sourceSet.manifest.srcFile("$name/$ANDROID_MANIFEST")
    }

    private fun Project.setDirectories(set: AndroidSourceDirectorySet, name: String, type: String) {
        set.directories.clear()
        set.directories.add("$name/$type")
        set.directories.add(layout.buildDirectory.dir("$GENERATED/$name/$type").get().asFile.path)
    }

    private fun Project.configureSourceSetDependencies(
        library: LibraryExtension,
        data: HubdleKotlinAndroidLibrary,
    ) {
        library.sourceSets.named(MAIN).configure { sourceSet: AndroidSourceSet ->
            configureDependencies(data.main(), sourceSet.dependencyConfigurations())
        }
        library.sourceSets.named(TEST).configure { sourceSet: AndroidSourceSet ->
            dependencies.add(sourceSet.implementationConfigurationName, KOTLIN_TEST_JUNIT)
            configureDependencies(data.test(), sourceSet.dependencyConfigurations())
        }
    }

    private fun AndroidSourceSet.dependencyConfigurations(): DependencyConfigurations =
        DependencyConfigurations(
            api = apiConfigurationName,
            implementation = implementationConfigurationName,
            compileOnly = compileOnlyConfigurationName,
            runtimeOnly = runtimeOnlyConfigurationName,
        )

    companion object {
        const val NAME: String = "library"
        const val PATH: String = "hubdle.kotlin.android.library"
        private const val ANDROID_LIBRARY_PLUGIN_ID: String = "com.android.library"
        private const val KOTLIN_TEST_JUNIT: String = "org.jetbrains.kotlin:kotlin-test-junit"
        private const val ANDROID_MANIFEST: String = "AndroidManifest.xml"
        private const val ASSETS: String = "assets"
        private const val GENERATED: String = "generated"
        private const val JAVA: String = "java"
        private const val KOTLIN: String = "kotlin"
        private const val MAIN: String = "main"
        private const val RES: String = "res"
        private const val RESOURCES: String = "resources"
        private const val TEST: String = "test"
    }
}
