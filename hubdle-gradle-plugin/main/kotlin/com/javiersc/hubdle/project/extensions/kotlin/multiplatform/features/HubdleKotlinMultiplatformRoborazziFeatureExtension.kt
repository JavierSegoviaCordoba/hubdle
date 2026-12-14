package com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features

import com.android.build.api.dsl.KotlinMultiplatformAndroidHostTestCompilation
import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryTarget
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.javiersc.hubdle.project.extensions.HubdleDslMarker
import com.javiersc.hubdle.project.extensions._internal.ApplicablePlugin.Scope
import com.javiersc.hubdle.project.extensions._internal.fallbackAction
import com.javiersc.hubdle.project.extensions._internal.getHubdleExtension
import com.javiersc.hubdle.project.extensions._internal.library
import com.javiersc.hubdle.project.extensions.apis.BaseHubdleExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleConfigurableExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleEnableableExtension
import com.javiersc.hubdle.project.extensions.apis.enableAndExecute
import com.javiersc.hubdle.project.extensions.dependencies._internal.aliases.androidx_compose_ui_test_junit4
import com.javiersc.hubdle.project.extensions.dependencies._internal.aliases.androidx_compose_ui_test_manifest
import com.javiersc.hubdle.project.extensions.dependencies._internal.aliases.jetbrains_compose_ui_test
import com.javiersc.hubdle.project.extensions.dependencies._internal.aliases.robolectric_robolectric
import com.javiersc.hubdle.project.extensions.dependencies._internal.aliases.takahirom_roborazzi_compose
import com.javiersc.hubdle.project.extensions.dependencies._internal.aliases.takahirom_roborazzi_compose_desktop
import com.javiersc.hubdle.project.extensions.dependencies._internal.aliases.takahirom_roborazzi_compose_ios
import com.javiersc.hubdle.project.extensions.kotlin._internal.forKotlinSetsDependencies
import com.javiersc.hubdle.project.extensions.kotlin.features.shared.hubdleComposeFeature
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.hubdleKotlinMultiplatform
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.targets.hubdleKotlinMultiplatformAndroid
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.targets.hubdleKotlinMultiplatformJvm
import com.javiersc.hubdle.project.extensions.shared.PluginId
import io.github.takahirom.roborazzi.RoborazziExtension
import javax.inject.Inject
import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.gradle.api.provider.SetProperty
import org.gradle.api.tasks.testing.Test
import org.gradle.internal.os.OperatingSystem
import org.gradle.kotlin.dsl.withType
import org.gradle.language.base.plugins.LifecycleBasePlugin.CHECK_TASK_NAME
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.mpp.KotlinNativeTargetWithTests
import org.jetbrains.kotlin.gradle.targets.jvm.KotlinJvmTarget
import org.jetbrains.kotlin.konan.target.Family

/**
 * Screenshot tests of Compose Multiplatform UI with
 * [Roborazzi](https://github.com/takahirom/roborazzi) on every target Roborazzi supports that the
 * project has: the desktop JVM (`jvm()`), Android (`android()`, with Robolectric in the host tests)
 * and iOS (experimental in Roborazzi). [targets] restricts it to some of them.
 *
 * It applies the `io.github.takahirom.roborazzi` plugin and adds the test dependencies of each
 * target. The reference images are kept in a directory per target under `screenshots`, so they can
 * be committed: `screenshots/jvm`, `screenshots/androidHostTest`,
 * `screenshots/iosSimulatorArm64`... A relative path given to `captureRoboImage("home/dark.png")`
 * is resolved from that directory, not from the project directory. The `recordRoborazzi<Target>`,
 * `compareRoborazzi<Target>` and `verifyRoborazzi<Target>` tasks record, compare and verify them.
 */
@HubdleDslMarker
public open class HubdleKotlinMultiplatformRoborazziFeatureExtension
@Inject
constructor(project: Project) : HubdleConfigurableExtension(project) {

    override val isEnabled: Property<Boolean> = property { false }

    override val oneOfExtensions: Set<HubdleEnableableExtension>
        get() =
            setOf(
                hubdleKotlinMultiplatformJvm,
                hubdleKotlinMultiplatformAndroid,
                hubdleKotlinMultiplatform.apple.ios,
            )

    override val requiredExtensions: Set<HubdleEnableableExtension>
        get() = setOf(hubdleKotlinMultiplatform, hubdleComposeFeature)

    /**
     * The targets with screenshot tests, among the ones the project has. By default every target
     * Roborazzi supports: [RoborazziTarget.Jvm], [RoborazziTarget.Android] and
     * [RoborazziTarget.Ios].
     */
    public val targets: SetProperty<RoborazziTarget> = setProperty {
        RoborazziTarget.entries.toSet()
    }

    /** Only these targets have screenshot tests, for example `targets(RoborazziTarget.Jvm)`. */
    @HubdleDslMarker
    public fun targets(vararg targets: RoborazziTarget) {
        this.targets.set(targets.toSet())
    }

    /**
     * Whether `check` depends on the `verifyRoborazzi<Target>` task of every selected target, so
     * `check` and `build` fail when a screenshot differs from its reference image. `true` by
     * default. The iOS tests only run on macOS, so on other hosts `check` doesn't verify them.
     */
    public val verifyOnCheck: Property<Boolean> = property { true }

    @HubdleDslMarker
    public fun verifyOnCheck(value: Boolean = true) {
        verifyOnCheck.set(value)
    }

    @HubdleDslMarker
    public fun roborazzi(action: Action<RoborazziExtension> = Action {}): Unit =
        fallbackAction(action)

    @OptIn(ExperimentalRoborazziApi::class)
    override fun Project.defaultConfiguration() {
        applicablePlugin(scope = Scope.CurrentProject, pluginId = PluginId.TakahiromRoborazzi)

        lazyConfigurable {
            val selectedTargets: Set<RoborazziTarget> = targets.get()
            configure<RoborazziExtension> {
                outputDir.convention(layout.projectDirectory.dir(REFERENCE_IMAGES_DIR))
                separateOutputDirs.convention(true)
            }
            configure<KotlinMultiplatformExtension> {
                if (RoborazziTarget.Jvm in selectedTargets) configureJvm()
                if (RoborazziTarget.Android in selectedTargets) configureAndroid()
                if (RoborazziTarget.Ios in selectedTargets) configureIos()
            }
            for (target in selectedTargets) {
                forKotlinSetsDependencies(target.testSourceSetName) {
                    for (alias in target.testDependencies) implementation(library(alias))
                }
            }
        }
    }

    private fun KotlinMultiplatformExtension.configureJvm() {
        targets.withType<KotlinJvmTarget>().configureEach { target ->
            target.testRuns.configureEach { testRun ->
                testRun.executionTask.configure { test ->
                    test.systemProperty(FILE_PATH_STRATEGY_PROPERTY, FILE_PATH_STRATEGY)
                }
                verifyOnCheck(roborazziVariantName(target.name, testRun.name))
            }
        }
    }

    private fun KotlinMultiplatformExtension.configureAndroid() {
        targets.withType<KotlinMultiplatformAndroidLibraryTarget>().configureEach { target ->
            target.withHostTest { isIncludeAndroidResources = true }
            target.compilations
                .withType<KotlinMultiplatformAndroidHostTestCompilation>()
                .configureEach { compilation ->
                    val variantName: String = compilation.componentName
                    val testTaskName = "test${variantName.capitalized()}"
                    tasks
                        .withType<Test>()
                        .named { name -> name == testTaskName }
                        .configureEach { test ->
                            test.systemProperty(FILE_PATH_STRATEGY_PROPERTY, FILE_PATH_STRATEGY)
                        }
                    verifyOnCheck(variantName)
                }
        }
    }

    private fun KotlinMultiplatformExtension.configureIos() {
        if (!OperatingSystem.current().isMacOsX) return
        targets
            .withType<KotlinNativeTargetWithTests<*>>()
            .matching { target -> target.konanTarget.family == Family.IOS }
            .configureEach { target ->
                target.testRuns.configureEach { testRun ->
                    verifyOnCheck(roborazziVariantName(target.name, testRun.name))
                }
            }
    }

    private fun verifyOnCheck(variantName: String) {
        val verifyTaskName = "verifyRoborazzi${variantName.capitalized()}"
        tasks.named(CHECK_TASK_NAME).configure { check ->
            check.dependsOn(
                verifyOnCheck.map { verify -> if (verify) listOf(verifyTaskName) else emptyList() }
            )
        }
    }
}

public interface HubdleKotlinMultiplatformRoborazziDelegateFeatureExtension : BaseHubdleExtension {

    public val roborazzi: HubdleKotlinMultiplatformRoborazziFeatureExtension
        get() = project.getHubdleExtension()

    @HubdleDslMarker
    public fun roborazzi(
        action: Action<HubdleKotlinMultiplatformRoborazziFeatureExtension> = Action {}
    ) {
        roborazzi.enableAndExecute(action)
    }
}

/** A target with Roborazzi screenshot tests. */
public enum class RoborazziTarget {
    /** The desktop JVM target, `jvm()`, with `roborazzi-compose-desktop`. */
    Jvm,

    /** The Android target, `android()`, with Robolectric in its host tests. */
    Android,

    /** The iOS targets, with `roborazzi-compose-ios`. Their tests only run on macOS. */
    Ios,
}

/** The source set of the screenshot tests of this target. */
internal val RoborazziTarget.testSourceSetName: String
    get() =
        when (this) {
            RoborazziTarget.Jvm -> "jvmTest"
            RoborazziTarget.Android -> "androidHostTest"
            RoborazziTarget.Ios -> "iosTest"
        }

/** The aliases of the `hubdle` version catalog that [testSourceSetName] depends on. */
internal val RoborazziTarget.testDependencies: List<String>
    get() =
        when (this) {
            RoborazziTarget.Jvm ->
                listOf(jetbrains_compose_ui_test, takahirom_roborazzi_compose_desktop)
            RoborazziTarget.Android ->
                listOf(
                    takahirom_roborazzi_compose,
                    robolectric_robolectric,
                    androidx_compose_ui_test_junit4,
                    androidx_compose_ui_test_manifest,
                )
            RoborazziTarget.Ios ->
                listOf(jetbrains_compose_ui_test, takahirom_roborazzi_compose_ios)
        }

/**
 * The name Roborazzi gives to the tasks of a Kotlin test run: the target name for its `test` run,
 * so `verifyRoborazziJvm` for `jvm()`, and the target name followed by the run name for the others.
 */
internal fun roborazziVariantName(targetName: String, testRunName: String): String =
    if (testRunName == "test") targetName else "$targetName${testRunName.capitalized()}"

private fun String.capitalized(): String = replaceFirstChar(Char::uppercaseChar)

private const val REFERENCE_IMAGES_DIR = "screenshots"

/**
 * Overridden by the `roborazzi.record.filePathStrategy` Gradle property, as Roborazzi documents.
 */
private const val FILE_PATH_STRATEGY_PROPERTY = "roborazzi.record.filePathStrategy"
private const val FILE_PATH_STRATEGY = "relativePathFromRoborazziContextOutputDirectory"
