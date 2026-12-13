package com.javiersc.hubdle.project.extensions.config.versioning.calver

import com.javiersc.gradle.project.extensions.isRootProject
import com.javiersc.gradle.properties.extensions.getStringProperty
import com.javiersc.hubdle.project.extensions.HubdleDslMarker
import com.javiersc.hubdle.project.extensions._internal.ApplicablePlugin.Scope
import com.javiersc.hubdle.project.extensions._internal.getHubdleExtension
import com.javiersc.hubdle.project.extensions.apis.BaseHubdleEnableableExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleConfigurableExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleEnableableExtension
import com.javiersc.hubdle.project.extensions.config.versioning.hubdleVersioning
import com.javiersc.hubdle.project.extensions.shared.PluginId
import com.javiersc.semver.project.gradle.plugin.CalverExtension
import com.javiersc.semver.project.gradle.plugin.VersionMapper
import javax.inject.Inject
import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.the

@HubdleDslMarker
public abstract class HubdleConfigVersioningCalverExtension @Inject constructor(project: Project) :
    HubdleConfigurableExtension(project) {

    override val isEnabled: Property<Boolean> = property { false }

    override val requiredExtensions: Set<HubdleEnableableExtension>
        get() = setOf(hubdleVersioning)

    public val tagPrefix: Property<String> = defaultTagPrefix()

    public fun mapVersion(action: VersionMapper) {
        withCalverPlugin { it.mapVersion(action) }
    }

    @HubdleDslMarker
    public fun calver(action: Action<CalverExtension> = Action {}): Unit = withCalverPlugin(action)

    override fun Project.defaultConfiguration() {
        applicablePlugin(
            scope = Scope.CurrentProject,
            pluginId = PluginId.JavierscCalverGradlePlugin,
        )
        withCalverPlugin {
            configure<CalverExtension> { //
                tagPrefix.set(hubdleCalver.tagPrefix)
            }
        }
    }

    private fun defaultTagPrefix(): Property<String> = property {
        if (isRootProject) getStringProperty("calver.tagPrefix").orNull ?: "" else ""
    }
}

internal fun BaseHubdleEnableableExtension.withCalverPlugin(action: Action<CalverExtension>) {
    withPlugin(pluginId = PluginId.JavierscCalverGradlePlugin) { action.execute(project.the()) }
}

internal val HubdleEnableableExtension.hubdleCalver: HubdleConfigVersioningCalverExtension
    get() = getHubdleExtension()
