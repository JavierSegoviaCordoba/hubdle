package com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features

import com.javiersc.hubdle.project.extensions.HubdleDslMarker
import com.javiersc.hubdle.project.extensions._internal.ApplicablePlugin.Scope
import com.javiersc.hubdle.project.extensions._internal.JVM_TEST
import com.javiersc.hubdle.project.extensions._internal.fallbackAction
import com.javiersc.hubdle.project.extensions._internal.getHubdleExtension
import com.javiersc.hubdle.project.extensions._internal.library
import com.javiersc.hubdle.project.extensions.apis.BaseHubdleExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleConfigurableExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleEnableableExtension
import com.javiersc.hubdle.project.extensions.apis.enableAndExecute
import com.javiersc.hubdle.project.extensions.dependencies._internal.aliases.jetbrains_compose_ui_test
import com.javiersc.hubdle.project.extensions.dependencies._internal.aliases.takahirom_roborazzi_compose_desktop
import com.javiersc.hubdle.project.extensions.kotlin._internal.forKotlinSetsDependencies
import com.javiersc.hubdle.project.extensions.kotlin.features.shared.hubdleComposeFeature
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.hubdleKotlinMultiplatform
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.targets.hubdleKotlinMultiplatformJvm
import com.javiersc.hubdle.project.extensions.shared.PluginId
import io.github.takahirom.roborazzi.RoborazziExtension
import javax.inject.Inject
import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.gradle.kotlin.dsl.withType
import org.gradle.language.base.plugins.LifecycleBasePlugin.CHECK_TASK_NAME
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.targets.jvm.KotlinJvmTarget

/**
 * Screenshot tests of Compose Multiplatform UI with
 * [Roborazzi](https://github.com/takahirom/roborazzi) on the desktop JVM target (`jvm()`).
 *
 * It applies the `io.github.takahirom.roborazzi` plugin, adds `roborazzi-compose-desktop` and
 * Compose `ui-test` to `jvmTest`, and keeps the reference images in `jvm/test/screenshots`, next to
 * the tests that capture them, so they can be committed. A relative path given to
 * `captureRoboImage("home/dark.png")` is resolved from that directory, not from the project
 * directory. The `recordRoborazziJvm`, `compareRoborazziJvm` and `verifyRoborazziJvm` tasks record,
 * compare and verify them.
 */
@HubdleDslMarker
public open class HubdleKotlinMultiplatformRoborazziFeatureExtension
@Inject
constructor(project: Project) : HubdleConfigurableExtension(project) {

    override val isEnabled: Property<Boolean> = property { false }

    override val requiredExtensions: Set<HubdleEnableableExtension>
        get() = setOf(hubdleKotlinMultiplatform, hubdleKotlinMultiplatformJvm, hubdleComposeFeature)

    /**
     * Whether `check` depends on `verifyRoborazzi<Target>` of every JVM target, so `check` and
     * `build` fail when a screenshot differs from its reference image. `true` by default.
     */
    public val verifyOnCheck: Property<Boolean> = property { true }

    @HubdleDslMarker
    public fun verifyOnCheck(value: Boolean = true) {
        verifyOnCheck.set(value)
    }

    @HubdleDslMarker
    public fun roborazzi(action: Action<RoborazziExtension> = Action {}): Unit =
        fallbackAction(action)

    override fun Project.defaultConfiguration() {
        applicablePlugin(scope = Scope.CurrentProject, pluginId = PluginId.TakahiromRoborazzi)

        lazyConfigurable {
            configure<RoborazziExtension> {
                outputDir.convention(layout.projectDirectory.dir(REFERENCE_IMAGES_DIR))
            }
            configure<KotlinMultiplatformExtension> {
                targets.withType<KotlinJvmTarget>().configureEach { target ->
                    target.testRuns.configureEach { testRun ->
                        testRun.executionTask.configure { test ->
                            test.systemProperty(FILE_PATH_STRATEGY_PROPERTY, FILE_PATH_STRATEGY)
                        }
                    }
                    val verifyTaskName: String =
                        "verifyRoborazzi${target.name.replaceFirstChar(Char::uppercaseChar)}"
                    tasks.named(CHECK_TASK_NAME).configure { check ->
                        check.dependsOn(
                            verifyOnCheck.map { verify ->
                                if (verify) listOf(verifyTaskName) else emptyList()
                            }
                        )
                    }
                }
            }
            forKotlinSetsDependencies(JVM_TEST) {
                implementation(library(jetbrains_compose_ui_test))
                implementation(library(takahirom_roborazzi_compose_desktop))
            }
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

private const val REFERENCE_IMAGES_DIR = "jvm/test/screenshots"

/**
 * Overridden by the `roborazzi.record.filePathStrategy` Gradle property, as Roborazzi documents.
 */
private const val FILE_PATH_STRATEGY_PROPERTY = "roborazzi.record.filePathStrategy"
private const val FILE_PATH_STRATEGY = "relativePathFromRoborazziContextOutputDirectory"
