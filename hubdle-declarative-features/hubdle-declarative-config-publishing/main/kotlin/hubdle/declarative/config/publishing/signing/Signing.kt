package hubdle.declarative.config.publishing.signing

import hubdle.platform.HubdleProperties
import hubdle.platform.findBooleanPropertyOrEnvironmentVariable
import hubdle.platform.findPropertyOrEnvironmentVariable
import org.gradle.api.Project

internal data class Signing(
    val gnupgKey: String,
    val gnupgPassphrase: String,
    val shouldSign: Boolean,
)

internal fun Project.defaultSigning(): Signing =
    Signing(
        gnupgKey =
            findPropertyOrEnvironmentVariable(GNUPG_KEY, GNUPG_KEY).orEmpty().replace("\\n", "\n"),
        gnupgPassphrase =
            findPropertyOrEnvironmentVariable(GNUPG_PASSPHRASE, GNUPG_PASSPHRASE).orEmpty(),
        shouldSign = findBooleanPropertyOrEnvironmentVariable(SIGN, SIGN) ?: false,
    )

private const val GNUPG_KEY: String = HubdleProperties.Signing.GnupgKey
private const val GNUPG_PASSPHRASE: String = HubdleProperties.Signing.GnupgPassphrase
private const val SIGN: String = HubdleProperties.Publishing.Sign
