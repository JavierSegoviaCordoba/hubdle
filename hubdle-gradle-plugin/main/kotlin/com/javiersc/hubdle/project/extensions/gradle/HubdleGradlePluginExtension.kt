package com.javiersc.hubdle.project.extensions.gradle

import com.javiersc.hubdle.project.extensions.HubdleDslMarker
import com.javiersc.hubdle.project.extensions._internal.ApplicablePlugin.Scope
import com.javiersc.hubdle.project.extensions._internal.MAIN
import com.javiersc.hubdle.project.extensions._internal.TEST
import com.javiersc.hubdle.project.extensions._internal.TEST_FIXTURES
import com.javiersc.hubdle.project.extensions._internal.TEST_FUNCTIONAL
import com.javiersc.hubdle.project.extensions._internal.TEST_INTEGRATION
import com.javiersc.hubdle.project.extensions._internal.TEST_KIT_FUNCTIONAL_TEST
import com.javiersc.hubdle.project.extensions._internal.TEST_KIT_FUNCTIONAL_TEST_IMPLEMENTATION
import com.javiersc.hubdle.project.extensions._internal.getHubdleExtension
import com.javiersc.hubdle.project.extensions._internal.library
import com.javiersc.hubdle.project.extensions.apis.BaseHubdleExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleConfigurableExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleEnableableExtension
import com.javiersc.hubdle.project.extensions.apis.enableAndExecute
import com.javiersc.hubdle.project.extensions.config.publishing.gradle.portal.configurableGradlePortalPublishing
import com.javiersc.hubdle.project.extensions.config.publishing.maven.hubdlePublishingMavenPom
import com.javiersc.hubdle.project.extensions.dependencies._internal.aliases.javiersc_gradle_extensions
import com.javiersc.hubdle.project.extensions.dependencies._internal.aliases.javiersc_gradle_test_extensions
import com.javiersc.hubdle.project.extensions.gradle._internal.remapTestKitFunctionalTestDirs
import com.javiersc.hubdle.project.extensions.gradle._internal.testKitFunctionalTestSourceSet
import com.javiersc.hubdle.project.extensions.java.hubdleJava
import com.javiersc.hubdle.project.extensions.kotlin._internal.configureAdditionalTestCompilations
import com.javiersc.hubdle.project.extensions.kotlin._internal.forKotlinSetsDependencies
import com.javiersc.hubdle.project.extensions.kotlin.jvm.hubdleKotlinJvm
import com.javiersc.hubdle.project.extensions.shared.HubdleGradleDependencies
import com.javiersc.hubdle.project.extensions.shared.PluginId
import com.javiersc.hubdle.project.tasks._internal.lifecycle.TestsTask
import javax.inject.Inject
import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.provider.Property
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType
import org.gradle.plugin.devel.GradlePluginDevelopmentExtension
import org.gradle.plugin.devel.tasks.ValidatePlugins
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension

public open class HubdleGradlePluginExtension @Inject constructor(project: Project) :
    HubdleConfigurableExtension(project), HubdleGradleDependencies {

    override val isEnabled: Property<Boolean> = property { false }

    override val oneOfExtensions: Set<HubdleEnableableExtension>
        get() = setOf(hubdleJava, hubdleKotlinJvm)

    public val extendedGradle: Property<Boolean> = property { true }

    @HubdleDslMarker
    public fun extendedGradle(extendedGradle: Boolean) {
        this.extendedGradle.set(extendedGradle)
    }

    public val compilerPluginDevKit: HubdleGradlePluginDevKitExtension
        get() = getHubdleExtension()

    /**
     * Builds this Gradle plugin, the one that applies a Kotlin compiler plugin, with the Kotlin
     * Compiler Plugin DevKit.
     */
    @HubdleDslMarker
    public fun compilerPluginDevKit(action: Action<HubdleGradlePluginDevKitExtension> = Action {}) {
        compilerPluginDevKit.enableAndExecute(action)
    }

    @HubdleDslMarker
    public fun gradlePlugin(action: Action<GradlePluginDevelopmentExtension>) {
        lazyConfigurable { action.execute(the()) }
    }

    override fun Project.defaultConfiguration() {
        applicablePlugin(scope = Scope.CurrentProject, pluginId = PluginId.JavaGradlePlugin)
        applicablePlugin(scope = Scope.CurrentProject, pluginId = PluginId.MavenPublish)
        applicablePlugin(scope = Scope.CurrentProject, pluginId = PluginId.AutonomousappsTestkit)

        beforeConfigurable {
            check(!hubdleKotlinJvm.isTestFunctionalEnabled.get()) {
                """
                |The Gradle TestKit plugin already creates the functional tests of Gradle plugins, in
                |`$TEST_FUNCTIONAL/kotlin`. Remove `testFunctional { }`, and configure them with
                |`kotlin { jvm { kotlin { sourceSets.named("$TEST_KIT_FUNCTIONAL_TEST") { } } } }`.
                """
                    .trimMargin()
            }
        }

        lazyConfigurable {
            val functionalTest: SourceSet =
                checkNotNull(testKitFunctionalTestSourceSet) {
                    "The Gradle TestKit plugin has no `$TEST_KIT_FUNCTIONAL_TEST` source set"
                }
            configureFunctionalTest(functionalTest)
        }

        lazyConfigurable {
            tasks.withType<ValidatePlugins>().configureEach { validatePlugins ->
                validatePlugins.enableStricterValidation.set(true)
            }

            if (extendedGradle.get()) {
                forKotlinSetsDependencies(MAIN) {
                    implementation(gradleApi())
                    implementation(gradleKotlinDsl())
                    implementation(library(javiersc_gradle_extensions))
                }
                forKotlinSetsDependencies(
                    TEST,
                    TEST_FUNCTIONAL,
                    TEST_INTEGRATION,
                    TEST_FIXTURES,
                    TEST_KIT_FUNCTIONAL_TEST,
                ) {
                    implementation(gradleTestKit())
                    implementation(library(javiersc_gradle_test_extensions))
                }
            }
        }

        lazyConfigurable {
            configure<GradlePluginDevelopmentExtension> {
                configure<SourceSetContainer> {
                    val sets: List<SourceSet> =
                        listOfNotNull(findByName(TEST_FUNCTIONAL), findByName(TEST_INTEGRATION))
                    testSourceSets.addAll(sets)
                }
            }
        }

        lazyConfigurable(
            config = {
                configure<GradlePluginDevelopmentExtension> {
                    val gradlePluginDevelopmentExtension = this
                    gradlePluginDevelopmentExtension.website.set(hubdlePublishingMavenPom.url)
                    gradlePluginDevelopmentExtension.vcsUrl.set(hubdlePublishingMavenPom.scmUrl)
                }
            }
        )

        configurableGradlePortalPublishing()
    }

    private fun Project.configureFunctionalTest(functionalTest: SourceSet) {
        remapTestKitFunctionalTestDirs(functionalTest)
        configure<KotlinProjectExtension> {
            configureAdditionalTestCompilations(TEST_KIT_FUNCTIONAL_TEST)
        }
        dependencies {
            add(TEST_KIT_FUNCTIONAL_TEST_IMPLEMENTATION, project)
            if (hubdleKotlinJvm.isTestFixturesFullEnabled.get()) {
                add(TEST_KIT_FUNCTIONAL_TEST_IMPLEMENTATION, testFixtures(project))
            }
        }
        tasks.named(TestsTask.NAME).configure { task: Task ->
            task.dependsOn(tasks.named(TEST_KIT_FUNCTIONAL_TEST))
        }
    }
}

public interface HubdleGradlePluginDelegateFeatureExtension : BaseHubdleExtension {

    public val plugin: HubdleGradlePluginExtension
        get() = project.getHubdleExtension()

    @HubdleDslMarker
    public fun plugin(action: Action<HubdleGradlePluginExtension> = Action {}) {
        plugin.enableAndExecute(action)
    }
}

internal val HubdleEnableableExtension.hubdleGradlePlugin: HubdleGradlePluginExtension
    get() = getHubdleExtension()
