package com.javiersc.hubdle.project.extensions.kotlin._internal

import com.android.build.api.dsl.AndroidSourceDirectorySet
import com.android.build.api.dsl.AndroidSourceSet
import com.android.build.gradle.internal.tasks.factory.dependsOn
import com.javiersc.gradle.properties.extensions.setProperty
import com.javiersc.hubdle.project.extensions._internal.ApplicablePlugin.Scope
import com.javiersc.hubdle.project.extensions._internal.COMMON_MAIN
import com.javiersc.hubdle.project.extensions._internal.FUNCTIONAL_TEST
import com.javiersc.hubdle.project.extensions._internal.FUNCTIONAL_TEST_IMPLEMENTATION
import com.javiersc.hubdle.project.extensions._internal.INTEGRATION_TEST
import com.javiersc.hubdle.project.extensions._internal.INTEGRATION_TEST_IMPLEMENTATION
import com.javiersc.hubdle.project.extensions._internal.MAIN
import com.javiersc.hubdle.project.extensions._internal.TEST_FIXTURES
import com.javiersc.hubdle.project.extensions._internal.androidSourceSetsOrNull
import com.javiersc.hubdle.project.extensions._internal.kotlinSourceSetsOrNull
import com.javiersc.hubdle.project.extensions._internal.withCompose
import com.javiersc.hubdle.project.extensions._internal.withKotlinMultiplatform
import com.javiersc.hubdle.project.extensions.apis.HubdleConfigurableExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleSourceSetConfigurableExtension as HubdleSrcSetConfExt
import com.javiersc.hubdle.project.extensions.shared.PluginId
import com.javiersc.hubdle.project.extensions.shared.PluginId.JetbrainsKotlinMultiplatform
import com.javiersc.hubdle.project.tasks._internal.lifecycle.TestsTask
import com.javiersc.kotlin.stdlib.decapitalize
import java.io.File
import org.gradle.api.Project
import org.gradle.api.file.SourceDirectorySet
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.plugins.JavaPlugin.TEST_TASK_NAME
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.TaskProvider
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.findByType
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.register
import org.gradle.language.base.plugins.LifecycleBasePlugin.CHECK_TASK_NAME
import org.jetbrains.compose.resources.ResourcesExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.gradle.dsl.KotlinSingleTargetExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinCompilation
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet
import org.jetbrains.kotlin.gradle.plugin.KotlinTarget

internal fun HubdleSrcSetConfExt<*>.configurableTestFixtures() {
    applicablePlugin(
        isEnabled = isTestFixturesFullEnabled,
        scope = Scope.CurrentProject,
        pluginId = PluginId.JavaTestFixtures,
    )
    lazyConfigurable(isEnabled = isTestFixturesFullEnabled) {
        configure<KotlinProjectExtension> {
            targets.map { target ->
                val testFixturesCompilation = target.testFixturesCompilation
                val mainCompilation = target.mainCompilation
                if (testFixturesCompilation != null && mainCompilation != null) {
                    testFixturesCompilation.associateWith(mainCompilation)
                }
            }
        }
    }
}

internal fun HubdleSrcSetConfExt<*>.configurableIntegrationTestSourceSets() =
    lazyConfigurable(isEnabled = isIntegrationTestFullEnabled) {
        val integrationTestSourceSet = the<SourceSetContainer>().maybeCreate(INTEGRATION_TEST)
        val existingTestTask: Provider<Set<String>> = project.existingTestTask()

        val integrationTestTask: TaskProvider<Test> =
            tasks.register<Test>("integrationTest") {
                testClassesDirs = integrationTestSourceSet.output.classesDirs
                classpath = integrationTestSourceSet.runtimeClasspath
                mustRunAfter(existingTestTask)
            }

        tasks.named(CHECK_TASK_NAME).dependsOn(integrationTestTask)

        tasks.named(TestsTask.NAME).dependsOn(integrationTestTask)

        project.dependencies {
            add(INTEGRATION_TEST_IMPLEMENTATION, project)
            if (isTestFixturesFullEnabled.get()) {
                add(INTEGRATION_TEST_IMPLEMENTATION, project.dependencies.testFixtures(project))
            }
        }
    }

internal fun HubdleSrcSetConfExt<KotlinSourceSet>.configurableKotlinIntegrationTestSourceSets() {
    lazyConfigurable(isEnabled = isIntegrationTestFullEnabled) {
        configure<KotlinProjectExtension> {
            sourceSets.maybeCreate(INTEGRATION_TEST)
            targets.forEach { target ->
                target.configureAdditionalTestCompilations(INTEGRATION_TEST)
            }
        }
        integrationTest.configure {
            it.dependencies {
                implementation(project)
                if (isTestFixturesFullEnabled.get()) {
                    implementation(project.dependencies.testFixtures(project))
                }
            }
        }
    }
}

internal fun HubdleSrcSetConfExt<*>.configurableFunctionalTestSourceSets(
    isEnabled: Property<Boolean> = isFunctionalTestFullEnabled
) {
    lazyConfigurable(isEnabled = isEnabled) {
        val functionalTestSourceSet = the<SourceSetContainer>().maybeCreate(FUNCTIONAL_TEST)
        val existingTestTask: Provider<Set<String>> = project.existingTestTask()

        val functionalTestTask: TaskProvider<Test> =
            tasks.register<Test>("functionalTest") {
                testClassesDirs = functionalTestSourceSet.output.classesDirs
                classpath = functionalTestSourceSet.runtimeClasspath
                mustRunAfter(existingTestTask)
            }

        tasks.named(CHECK_TASK_NAME).dependsOn(functionalTestTask)

        tasks.named(TestsTask.NAME).dependsOn(functionalTestTask)

        project.dependencies {
            add(FUNCTIONAL_TEST_IMPLEMENTATION, project)
            if (isTestFixturesFullEnabled.get()) {
                add(FUNCTIONAL_TEST_IMPLEMENTATION, project.dependencies.testFixtures(project))
            }
        }
    }
}

internal fun HubdleSrcSetConfExt<KotlinSourceSet>.configurableKotlinFunctionalTestSourceSets(
    isEnabled: Property<Boolean> = isFunctionalTestFullEnabled
) {
    lazyConfigurable(isEnabled = isEnabled) {
        configure<KotlinProjectExtension> {
            sourceSets.maybeCreate(FUNCTIONAL_TEST)
            targets.forEach { target ->
                target.configureAdditionalTestCompilations(FUNCTIONAL_TEST)
            }
        }
        functionalTest.configure {
            it.dependencies {
                implementation(project)
                if (isTestFixturesFullEnabled.get()) {
                    implementation(project.dependencies.testFixtures(project))
                }
            }
        }
    }
}

internal fun HubdleConfigurableExtension.configurableSrcDirs(
    targets: SetProperty<String> = setProperty { emptySet() }
) {
    fun SourceDirectorySet.setSrc(name: Provider<String>, dirName: String) {
        setSrcDirs(emptySet<File>())
        srcDirs(project.normalAndGeneratedDirs(name.map { "$it/$dirName" }))
    }

    beforeConfigurable {
        project.androidSourceSetsOrNull?.configureEach { set: AndroidSourceSet ->
            project.configureAndroidSourceSetDirs(set)
        }

        project.extensions.findByType<JavaPluginExtension>()?.sourceSets?.configureEach { set ->
            val name: Provider<String> = project.calculateKmpSourceSetDirectory(set.name, targets)
            set.java.setSrc(name, "java")
            set.kotlin?.setSrc(name, "kotlin")
            set.resources.setSrc(name, "resources")
        }

        if (!project.pluginManager.hasPlugin(JetbrainsKotlinMultiplatform.id)) {
            project.kotlinSourceSetsOrNull?.configureEach { set ->
                val name: Provider<String> =
                    project.calculateKmpSourceSetDirectory(set.name, targets)
                set.kotlin.setSrc(name, "kotlin")
                set.resources.setSrc(name, "resources")
            }
        }
    }

    // The multiplatform directories replace the default ones as soon as the source sets are
    // created, so the directories other plugins add to them, as the code Compose resources
    // generates, are kept
    initialConfigurable {
        project.withKotlinMultiplatform {
            sourceSets.configureEach { set ->
                val name: Provider<String> =
                    project.calculateKmpSourceSetDirectory(set.name, targets)
                set.kotlin.setSrc(name, "kotlin")
                set.resources.setSrc(name, "resources")

                // Compose resources are in `resources/compose`, as
                // `common/main/resources/compose`, and Compose packages them, so they are not
                // also packaged as plain resources
                project.withCompose {
                    extensions
                        .getByType<ResourcesExtension>()
                        .customDirectory(
                            sourceSetName = set.name,
                            directoryProvider =
                                name.map { dir ->
                                    project.layout.projectDirectory.dir("$dir/resources/compose")
                                },
                        )
                    set.resources.exclude("compose/**")
                }
            }
        }
    }
}

/**
 * The Android source set directories are in a directory with the name of the source set, as
 * `main/kotlin` or `main/AndroidManifest.xml`, plus the generated ones, as
 * `build/generated/main/kotlin`.
 *
 * The Android Gradle plugin doesn't allow providers in its source sets, so they are paths.
 */
private fun Project.configureAndroidSourceSetDirs(set: AndroidSourceSet) {
    val generatedDir: File = layout.buildDirectory.asFile.get().resolve("generated/${set.name}")
    set.setRoot(set.name)
    for ((directorySet: AndroidSourceDirectorySet, dirName: String) in
        listOf(
            set.assets to "assets",
            set.java to "java",
            set.kotlin to "kotlin",
            set.res to "res",
            set.resources to "resources",
        )) {
        directorySet.directories.add(generatedDir.resolve(dirName).path)
    }
}

internal fun Project.normalAndGeneratedDirs(dir: Provider<String>): SetProperty<File> =
    setProperty {
        setOf(
            projectDir.resolve(dir.get()),
            layout.buildDirectory.asFile.get().resolve("generated").resolve(dir.get()),
        )
    }

private fun Project.calculateKmpSourceSetDirectory(
    name: String,
    targetsProp: SetProperty<String>,
): Provider<String> = project.provider {
    val targets: Set<String> = targetsProp.get().toSet()
    val target: String? =
        targets
            .filter { target -> name.startsWith(target) }
            .maxByOrNull { target -> target.count() }

    val directory: String =
        when {
            name.startsWith("androidNative") && target == "android" -> {
                val type = name.substringAfter("androidNative").decapitalize()
                "androidNative/$type"
            }
            target != null -> {
                val type = name.substringAfter(target).decapitalize()
                "$target/$type"
            }
            else -> name
        }
    directory
}

private val SourceSet.kotlin: SourceDirectorySet?
    get() = (this as ExtensionAware).extensions.findByName("kotlin") as? SourceDirectorySet

internal fun KotlinProjectExtension.configureAdditionalTestCompilations(name: String) {
    targets.forEach { target -> target.configureAdditionalTestCompilations(name) }
}

private fun KotlinTarget.configureAdditionalTestCompilations(name: String) {
    val additionalTestCompilation = compilation(name)
    val testFixturesCompilation = testFixturesCompilation
    val mainCompilation = mainCompilation

    if (additionalTestCompilation != null) {
        mainCompilation?.let(additionalTestCompilation::associateWith)
        testFixturesCompilation?.let(additionalTestCompilation::associateWith)
    }
}

private val KotlinTarget.mainCompilation: KotlinCompilation<*>?
    get() = compilation(COMMON_MAIN) ?: compilation(MAIN)

private val KotlinTarget.testFixturesCompilation: KotlinCompilation<*>?
    get() = compilation(TEST_FIXTURES)

private fun KotlinTarget.compilation(name: String): KotlinCompilation<*>? =
    compilations.findByName(name)

private val KotlinProjectExtension.targets: Iterable<KotlinTarget>
    get() =
        when (this) {
            is KotlinSingleTargetExtension<*> -> listOf(this.target)
            is KotlinMultiplatformExtension -> targets
            else -> error("Unexpected 'kotlin' extension $this")
        }

private fun Project.existingTestTask(): Provider<Set<String>> = provider {
    tasks.names.intersect(setOf(TEST_TASK_NAME))
}
