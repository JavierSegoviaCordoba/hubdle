package com.javiersc.hubdle.settings.extensions

import com.javiersc.hubdle.settings.HubdleSettingsDslMarker
import javax.inject.Inject
import kotlinx.kover.gradle.aggregation.settings.dsl.KoverSettingsExtension
import org.gradle.api.Action
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Property
import org.gradle.kotlin.dsl.property

@HubdleSettingsDslMarker
public open class HubdleCoverageExtension
@Inject
constructor(objects: ObjectFactory, private val koverSettings: KoverSettingsExtension) {

    public val isEnabled: Property<Boolean> = objects.property<Boolean>().convention(false)

    public fun enabled(enabled: Boolean = true) {
        isEnabled.set(enabled)
    }

    @HubdleSettingsDslMarker
    public fun kover(action: Action<KoverSettingsExtension>) {
        action.execute(koverSettings)
    }
}
