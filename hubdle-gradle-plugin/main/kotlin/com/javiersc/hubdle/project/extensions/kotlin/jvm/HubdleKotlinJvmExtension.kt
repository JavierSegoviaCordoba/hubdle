package com.javiersc.hubdle.project.extensions.kotlin.jvm

import com.javiersc.hubdle.project.extensions.HubdleDslMarker
import com.javiersc.hubdle.project.extensions._internal.ApplicablePlugin.Scope
import com.javiersc.hubdle.project.extensions._internal.TEST_KIT_FUNCTIONAL_TEST
import com.javiersc.hubdle.project.extensions._internal.configurableDependencies
import com.javiersc.hubdle.project.extensions._internal.fallbackAction
import com.javiersc.hubdle.project.extensions._internal.getHubdleExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleEnableableExtension
import com.javiersc.hubdle.project.extensions.apis.enableAndExecute
import com.javiersc.hubdle.project.extensions.config.publishing.maven.configurableMavenPublishing
import com.javiersc.hubdle.project.extensions.gradle.hubdleGradlePlugin
import com.javiersc.hubdle.project.extensions.kotlin._internal.configurableKotlinTestFunctionalSourceSets
import com.javiersc.hubdle.project.extensions.kotlin._internal.configurableKotlinTestIntegrationSourceSets
import com.javiersc.hubdle.project.extensions.kotlin._internal.configurableSrcDirs
import com.javiersc.hubdle.project.extensions.kotlin._internal.configurableTestFixtures
import com.javiersc.hubdle.project.extensions.kotlin._internal.configurableTestFunctionalSourceSets
import com.javiersc.hubdle.project.extensions.kotlin._internal.configurableTestIntegrationSourceSets
import com.javiersc.hubdle.project.extensions.kotlin.hubdleKotlin
import com.javiersc.hubdle.project.extensions.kotlin.jvm.features.HubdleKotlinJvmFeaturesExtension
import com.javiersc.hubdle.project.extensions.kotlin.shared.HubdleKotlinSourceSetConfigurableExtension
import com.javiersc.hubdle.project.extensions.shared.HubdleGradleDependencies
import com.javiersc.hubdle.project.extensions.shared.PluginId
import javax.inject.Inject
import org.gradle.api.Action
import org.gradle.api.NamedDomainObjectProvider
import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

@HubdleDslMarker
public open class HubdleKotlinJvmExtension @Inject constructor(project: Project) :
    HubdleKotlinSourceSetConfigurableExtension(project), HubdleGradleDependencies {

    override val project: Project
        get() = super.project

    override val isEnabled: Property<Boolean> = property { false }

    override val requiredExtensions: Set<HubdleEnableableExtension>
        get() = setOf(hubdleKotlin)

    public val features: HubdleKotlinJvmFeaturesExtension
        get() = getHubdleExtension()

    @HubdleDslMarker
    public fun features(action: Action<HubdleKotlinJvmFeaturesExtension>) {
        features.enableAndExecute(action)
    }

    @HubdleDslMarker
    public fun kotlin(action: Action<KotlinJvmProjectExtension>): Unit = fallbackAction(action)

    override val testFunctional: NamedDomainObjectProvider<KotlinSourceSet>
        get() =
            if (hubdleGradlePlugin.isFullEnabled.get()) {
                the<KotlinJvmProjectExtension>().sourceSets.named(TEST_KIT_FUNCTIONAL_TEST)
            } else {
                super.testFunctional
            }

    private val isHubdleTestFunctionalEnabled: Property<Boolean> = property {
        isTestFunctionalFullEnabled.get() && !hubdleGradlePlugin.isFullEnabled.get()
    }

    override fun Project.defaultConfiguration() {
        applicablePlugin(scope = Scope.CurrentProject, pluginId = PluginId.JetbrainsKotlinJvm)
        configurableTestFixtures()
        configurableSrcDirs()
        configurableTestIntegrationSourceSets()
        configurableKotlinTestIntegrationSourceSets()
        configurableTestFunctionalSourceSets(isEnabled = isHubdleTestFunctionalEnabled)
        configurableKotlinTestFunctionalSourceSets(isEnabled = isHubdleTestFunctionalEnabled)
        configurableDependencies()
        configurableMavenPublishing()
    }
}

internal val HubdleEnableableExtension.hubdleKotlinJvm: HubdleKotlinJvmExtension
    get() = getHubdleExtension()

internal val Project.hubdleKotlinJvm: HubdleKotlinJvmExtension
    get() = getHubdleExtension()
