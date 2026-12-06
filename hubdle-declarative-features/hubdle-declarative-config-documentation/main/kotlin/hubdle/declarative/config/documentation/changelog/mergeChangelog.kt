package hubdle.declarative.config.documentation.changelog

import hubdle.declarative.config.documentation.changelog.Changelog.Reference
import hubdle.declarative.config.documentation.changelog.Changelog.Version
import hubdle.declarative.config.documentation.changelog.Changelog.Version.Group
import hubdle.declarative.config.documentation.changelog.Changelog.Version.Group.Item

internal fun Changelog.merged(): Changelog {
    val versionsMap: Map<Version, List<Version>> = buildMap {
        for (version: Version in versions) {
            when {
                version.isFinal -> put(version, getOrDefault(version, emptyList()))
                version.hasFinal(keys) -> {
                    val versionKey: Version? = keys.versionKey(version)
                    if (versionKey != null) {
                        put(versionKey, getOrDefault(versionKey, emptyList()) + version)
                    }
                }
                else -> put(version, emptyList())
            }
        }
    }

    val mergedVersions: List<Version> =
        versionsMap.map { (version: Version, subVersions: List<Version>) ->
            val groups: List<Group> =
                (listOf(version) + subVersions).flatMap { subVersion: Version ->
                    subVersion.groups
                }
            val mergedGroups: List<Group> =
                groups.groupBy(Group::value).mapNotNull { (key: String, sameGroups: List<Group>) ->
                    val items: List<Item> = sameGroups.flatMap(Group::items)
                    if (version.isUnreleased || items.isNotEmpty()) Group(key, items) else null
                }
            Version(version.value, mergedGroups)
        }

    val mergedVersionNames: List<String> = mergedVersions.map(Version::version)
    val mergedReferences: List<Reference> = references.filter { reference: Reference ->
        reference.version in mergedVersionNames
    }

    return Changelog(header, mergedVersions, mergedReferences)
}

private fun Version.extractVersionWithoutStage(): String = version.takeWhile { char: Char ->
    char.isDigit() || char == '.'
}

private val Version.isUnreleased: Boolean
    get() = version.contains("Unreleased", ignoreCase = true)

private val Version.isFinal: Boolean
    get() = version.all { char: Char -> char.isDigit() || char == '.' }

private fun Version.hasFinal(finalVersions: Iterable<Version>): Boolean =
    finalVersions.any { finalVersion: Version ->
        finalVersion.version == extractVersionWithoutStage()
    }

private fun Iterable<Version>.versionKey(version: Version): Version? =
    firstOrNull { finalVersion: Version ->
        finalVersion.value.contains(version.extractVersionWithoutStage())
    }
