package com.javiersc.hubdle.project.extensions.apis

import com.javiersc.hubdle.project.extensions.HubdleDslMarker
import org.gradle.api.Action
import org.gradle.api.NamedDomainObjectProvider
import org.gradle.api.Project
import org.gradle.api.provider.Property

public abstract class HubdleSourceSetConfigurableExtension<T : Any>(project: Project) :
    HubdleMinimalSourceSetConfigurableExtension<T>(project) {

    override val project: Project
        get() = super.project

    public val isFunctionalTestEnabled: Property<Boolean> = property { false }

    internal val isFunctionalTestFullEnabled: Property<Boolean> = property {
        isFunctionalTestEnabled.get() && isFullEnabled.get()
    }

    public abstract val functionalTest: NamedDomainObjectProvider<T>

    @HubdleDslMarker
    public fun functionalTest(action: Action<T> = Action {}) {
        isFunctionalTestEnabled.set(true)
        lazyConfigurable { functionalTest.configure(action) }
    }

    public val isIntegrationTestEnabled: Property<Boolean> = property { false }

    internal val isIntegrationTestFullEnabled: Property<Boolean> = property {
        isIntegrationTestEnabled.get() && isFullEnabled.get()
    }

    public abstract val integrationTest: NamedDomainObjectProvider<T>

    @HubdleDslMarker
    public fun integrationTest(action: Action<T> = Action {}) {
        isIntegrationTestEnabled.set(true)
        lazyConfigurable { integrationTest.configure(action) }
    }

    public val isTestFixturesEnabled: Property<Boolean> = property { false }

    internal val isTestFixturesFullEnabled: Property<Boolean> = property {
        isTestFixturesEnabled.get() && isFullEnabled.get()
    }

    public abstract val testFixtures: NamedDomainObjectProvider<T>

    @HubdleDslMarker
    public fun testFixtures(action: Action<T> = Action {}) {
        isTestFixturesEnabled.set(true)
        lazyConfigurable { testFixtures.configure(action) }
    }
}
