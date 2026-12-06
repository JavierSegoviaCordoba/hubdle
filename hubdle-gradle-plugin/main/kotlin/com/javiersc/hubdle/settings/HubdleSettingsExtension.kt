package com.javiersc.hubdle.settings

import com.javiersc.hubdle.settings.extensions.HubdleAutoIncludeExtension
import com.javiersc.hubdle.settings.extensions.HubdleBuildScanExtension
import com.javiersc.hubdle.settings.extensions.HubdleCoverageExtension
import com.javiersc.hubdle.settings.extensions.HubdleVersionCatalogExtension
import javax.inject.Inject
import kotlinx.kover.gradle.aggregation.settings.dsl.KoverSettingsExtension
import org.gradle.api.Action
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property
import org.gradle.api.provider.ProviderFactory
import org.gradle.kotlin.dsl.newInstance
import org.gradle.kotlin.dsl.property

@HubdleSettingsDslMarker
public open class HubdleSettingsExtension
@Inject
constructor(
    private val objects: ObjectFactory,
    private val providers: ProviderFactory,
    koverSettings: KoverSettingsExtension,
) {

    public val autoInclude: HubdleAutoIncludeExtension = objects.newInstance()

    @HubdleSettingsDslMarker
    public fun autoInclude(action: Action<HubdleAutoIncludeExtension> = Action {}) {
        action.execute(autoInclude)
    }

    public val buildScan: HubdleBuildScanExtension = objects.newInstance()

    @HubdleSettingsDslMarker
    public fun buildScan(action: Action<HubdleBuildScanExtension> = Action {}) {
        action.execute(buildScan)
    }

    public val catalog: HubdleVersionCatalogExtension = objects.newInstance()

    @HubdleSettingsDslMarker
    public fun catalog(action: Action<HubdleVersionCatalogExtension> = Action {}) {
        action.execute(catalog)
    }

    public val coverage: HubdleCoverageExtension = objects.newInstance(koverSettings)

    @HubdleSettingsDslMarker
    public fun coverage(action: Action<HubdleCoverageExtension> = Action {}) {
        coverage.enabled()
        action.execute(coverage)
    }

    public val rootProjectName: Property<String> = property { "" }

    public val useOnAllProjects: Property<Boolean> = objects.property<Boolean>().convention(true)

    private inline fun <reified T : Any> property(crossinline value: () -> T?): Property<T> =
        objects.property<T>().convention(providers.provider { value() })
}
