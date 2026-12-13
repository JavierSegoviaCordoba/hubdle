package com.javiersc.hubdle.project.extensions.config.publishing.maven.central

import com.javiersc.hubdle.project.extensions.HubdleDslMarker
import com.javiersc.hubdle.project.extensions._internal.getHubdleExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleEnableableExtension
import com.javiersc.hubdle.project.extensions.config.publishing.HubdleConfigPublishingRepositoryExtension
import com.javiersc.hubdle.project.extensions.config.publishing.hubdlePublishing
import com.javiersc.hubdle.project.extensions.config.publishing.maven.hubdlePublishingMaven
import javax.inject.Inject
import org.gradle.api.Project

@HubdleDslMarker
public open class HubdleConfigPublishingMavenCentralExtension
@Inject
constructor(project: Project) : HubdleConfigPublishingRepositoryExtension(project) {

    override val requiredExtensions: Set<HubdleEnableableExtension>
        get() = setOf(hubdlePublishing, hubdlePublishingMaven)
}

internal val HubdleEnableableExtension.hubdlePublishingMavenCentral:
    HubdleConfigPublishingMavenCentralExtension
    get() = getHubdleExtension()
