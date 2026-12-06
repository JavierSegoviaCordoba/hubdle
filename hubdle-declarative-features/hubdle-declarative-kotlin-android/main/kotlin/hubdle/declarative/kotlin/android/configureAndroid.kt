package hubdle.declarative.kotlin.android

import com.android.build.api.dsl.AndroidSourceDirectorySet
import com.android.build.api.dsl.AndroidSourceSet
import com.android.build.api.dsl.CommonExtension
import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroid
import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroidSourceSet
import hubdle.platform.DependencyConfigurations
import hubdle.platform.androidNamespace
import hubdle.platform.configureDependencies
import org.gradle.api.Project
import org.gradle.api.provider.Provider

internal fun Project.configureAndroid(
    extension: CommonExtension,
    android: HubdleKotlinAndroid,
    main: Provider<HubdleKotlinAndroidSourceSet>,
    test: Provider<HubdleKotlinAndroidSourceSet>,
) {
    extension.namespace = android.namespace().orElse(androidNamespace()).get()
    extension.compileSdk = android.compileSdk().get()
    extension.defaultConfig.minSdk = android.minSdk().get()
    extension.sourceSets.configureEach { sourceSet: AndroidSourceSet ->
        configureSourceSet(sourceSet)
    }
    extension.sourceSets.named(MAIN).configure { sourceSet: AndroidSourceSet ->
        configureDependencies(main, sourceSet.dependencyConfigurations())
    }
    extension.sourceSets.named(TEST).configure { sourceSet: AndroidSourceSet ->
        dependencies.add(sourceSet.implementationConfigurationName, KOTLIN_TEST_JUNIT)
        configureDependencies(test, sourceSet.dependencyConfigurations())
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

private fun AndroidSourceSet.dependencyConfigurations(): DependencyConfigurations =
    DependencyConfigurations(
        api = apiConfigurationName,
        implementation = implementationConfigurationName,
        compileOnly = compileOnlyConfigurationName,
        runtimeOnly = runtimeOnlyConfigurationName,
    )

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
