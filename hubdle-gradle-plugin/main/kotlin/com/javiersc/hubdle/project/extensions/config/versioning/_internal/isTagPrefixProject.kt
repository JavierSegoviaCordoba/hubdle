package com.javiersc.hubdle.project.extensions.config.versioning._internal

import com.javiersc.gradle.properties.extensions.getStringProperty
import com.javiersc.hubdle.project.extensions.apis.HubdleEnableableExtension
import com.javiersc.hubdle.project.extensions.config.versioning.calver.hubdleCalver
import com.javiersc.hubdle.project.extensions.config.versioning.semver.hubdleSemver
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider

/**
 * `true` if the project has no versioning, or if its tag prefix is the one passed with the
 * `semver.tagPrefix` or `calver.tagPrefix` property (an empty one when it is not passed).
 */
internal val HubdleEnableableExtension.isTagPrefixProject: Boolean
    get() {
        val propertyName: String
        val projectTagPrefix: Property<String>
        when {
            hubdleCalver.isFullEnabled.get() -> {
                propertyName = "calver.tagPrefix"
                projectTagPrefix = hubdleCalver.tagPrefix
            }
            hubdleSemver.isFullEnabled.get() -> {
                propertyName = "semver.tagPrefix"
                projectTagPrefix = hubdleSemver.tagPrefix
            }
            else -> return true
        }
        val tagPrefix: String = project.getStringProperty(propertyName).orElse("").get()
        return projectTagPrefix.get() == tagPrefix
    }

/** The tag prefix of calver if it is enabled, otherwise the semver one. */
internal val HubdleEnableableExtension.versioningTagPrefix: Provider<String>
    get() =
        hubdleCalver.isFullEnabled.flatMap { isCalver: Boolean ->
            if (isCalver) hubdleCalver.tagPrefix else hubdleSemver.tagPrefix
        }
