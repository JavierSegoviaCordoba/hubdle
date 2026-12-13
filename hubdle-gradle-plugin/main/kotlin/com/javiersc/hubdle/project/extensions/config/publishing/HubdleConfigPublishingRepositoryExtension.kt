package com.javiersc.hubdle.project.extensions.config.publishing

import com.javiersc.hubdle.project.extensions.apis.HubdleEnableableExtension
import org.gradle.api.Project
import org.gradle.api.provider.Property

/**
 * A remote repository where Hubdle publishes, as Maven Central or the Gradle Plugin Portal.
 * `publishing()` enables it, and disabling it removes the repository, so nothing can be published
 * there, for example from the sandboxes of the tests:
 * ```kotlin
 * hubdle {
 *     config {
 *         publishing {
 *             mavenCentral { //
 *                 isEnabled.set(false)
 *             }
 *         }
 *     }
 * }
 * ```
 */
public abstract class HubdleConfigPublishingRepositoryExtension(project: Project) :
    HubdleEnableableExtension(project) {

    override val isEnabled: Property<Boolean> = property { true }

    override val requiredExtensions: Set<HubdleEnableableExtension>
        get() = setOf(hubdlePublishing)
}
