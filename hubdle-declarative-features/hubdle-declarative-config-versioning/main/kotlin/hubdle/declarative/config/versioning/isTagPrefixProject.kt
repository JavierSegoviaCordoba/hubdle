package hubdle.declarative.config.versioning

import com.javiersc.semver.project.gradle.plugin.SemverExtension
import hubdle.platform.HubdleProperties
import hubdle.platform.findGradleProperty
import org.gradle.api.Project

public fun Project.isTagPrefixProject(): Boolean {
    val semver: SemverExtension = extensions.findByType(SemverExtension::class.java) ?: return true
    val tagPrefix: String = findGradleProperty(HubdleProperties.Semver.TagPrefix).orEmpty()
    return semver.tagPrefix.orNull.orEmpty() == tagPrefix
}
