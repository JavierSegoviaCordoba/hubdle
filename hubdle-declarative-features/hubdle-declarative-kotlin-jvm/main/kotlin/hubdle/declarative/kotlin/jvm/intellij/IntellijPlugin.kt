package hubdle.declarative.kotlin.jvm.intellij

import hubdle.declarative.kotlin.jvm.dsl.HubdleKotlinJvmFeaturesIntellijPlugin
import hubdle.platform.HubdleProperties
import hubdle.platform.findPropertyOrEnvironmentVariable
import org.gradle.api.Project
import org.gradle.api.provider.Provider

internal data class IntellijPlugin(
    val sinceBuild: String,
    val version: String,
    val token: String,
    val jetbrainsMarketplaceCertificateChain: String,
    val jetbrainsMarketplaceKey: String,
    val jetbrainsMarketplaceKeyPassphrase: String,
)

internal fun Project.intellijPlugin(data: HubdleKotlinJvmFeaturesIntellijPlugin): IntellijPlugin =
    IntellijPlugin(
        sinceBuild = valueOrProperty(data.sinceBuild(), HubdleProperties.IntelliJ.SinceBuild),
        version = valueOrProperty(data.version(), HubdleProperties.IntelliJ.Version),
        token = valueOrProperty(data.token(), HubdleProperties.IntelliJ.Token),
        jetbrainsMarketplaceCertificateChain =
            valueOrProperty(
                data.jetbrainsMarketplaceCertificateChain(),
                HubdleProperties.JetBrains.MarketplaceCertificateChain,
            ),
        jetbrainsMarketplaceKey =
            valueOrProperty(
                data.jetbrainsMarketplaceKey(),
                HubdleProperties.JetBrains.MarketplaceKey,
            ),
        jetbrainsMarketplaceKeyPassphrase =
            valueOrProperty(
                data.jetbrainsMarketplaceKeyPassphrase(),
                HubdleProperties.JetBrains.MarketplaceKeyPassphrase,
            ),
    )

private fun Project.valueOrProperty(value: Provider<String>, property: String): String =
    value.orNull ?: findPropertyOrEnvironmentVariable(property, property).orEmpty()
