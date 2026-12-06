package hubdle.declarative.config.documentation.changelog

import com.javiersc.gradle.version.GradleVersion
import com.javiersc.kotlin.stdlib.endWithNewLine
import com.javiersc.kotlin.stdlib.removeDuplicateEmptyLines
import hubdle.declarative.config.documentation.changelog.Changelog.Reference
import hubdle.declarative.config.documentation.changelog.Changelog.Version
import hubdle.declarative.config.documentation.changelog.Changelog.Version.Group
import hubdle.declarative.config.documentation.changelog.Changelog.Version.Group.Item
import java.io.File

internal class Changelog(
    val header: String,
    val versions: List<Version>,
    val references: List<Reference>,
) {

    override fun toString(): String = buildString {
        appendLine(header)
        appendLine()
        for (version: Version in versions) {
            append("$version")
        }
        if (versions.isNotEmpty()) appendLine()
        for (reference: Reference in references) {
            appendLine(reference)
            appendLine()
        }
    }
        .lines()
        .dropLastWhile(String::isBlank)
        .joinToString("\n")
        .removeDuplicateEmptyLines()
        .endWithNewLine()

    internal class Version(val value: String, val groups: List<Group>) {

        val version: String
            get() =
                if (value.contains("[")) {
                    value.substringAfter("[").substringBefore("]")
                } else {
                    value
                        .substringAfterLast('#')
                        .substringBefore(" - ")
                        .filterNot(Char::isWhitespace)
                }

        override fun toString(): String = buildString {
            appendLine(value)
            appendLine()
            for (group: Group in groups) {
                append("$group")
            }
            if (groups.isEmpty()) {
                appendLine("${Item.ITEM_PREFIX} ${Item.NO_CHANGES}")
                appendLine()
            }
        }

        internal class Group(val value: String, val items: List<Item>) {

            override fun toString(): String = buildString {
                appendLine(value)
                appendLine()
                val isUpdated: Boolean = value.contains("Updated")
                for (item: Item in items) {
                    if (!isUpdated || !containsDependencyUpdated("$item")) appendLine("$item")
                }
                if (items.isNotEmpty()) appendLine()
            }

            private val String.isDependencyUpdate: Boolean
                get() = Item.DEPENDENCY_UPDATE_REGEX.containsMatchIn(this)

            private fun StringBuilder.containsDependencyUpdated(item: String): Boolean {
                if (!item.isDependencyUpdate) return false
                val addedDependencies: List<String> =
                    toString().lines().filter { line: String -> line.isDependencyUpdate }
                return addedDependencies.any { dependency: String ->
                    dependency.substringBefore("->") == item.substringBefore("->")
                }
            }

            internal class Item(val value: String) {

                override fun toString(): String = value.replace("- -", "-")

                companion object {
                    const val ITEM_PREFIX: String = "-"
                    const val NO_CHANGES: String = "No changes"
                    val DEPENDENCY_UPDATE_REGEX: Regex =
                        Regex(
                            """^(- *)+ (`*)+([a-zA-Z0-9.-]+)+([a-zA-Z0-9.-:-]+)+( -> )+([a-zA-Z0-9.-]+)+(`)"""
                        )
                }
            }
        }
    }

    internal class Reference(val value: String) {

        val version: String
            get() = value.substringAfter("[").substringBefore("]")

        override fun toString(): String = value
    }

    internal companion object
}

internal fun Changelog.Companion.fromFile(changelogFile: File): Changelog =
    fromString(changelogFile.readText())

internal fun Changelog.Companion.fromString(changelogText: String): Changelog {
    val lines: List<String> = changelogText.lines()
    val header: String = lines.first { line: String -> line.startsWith("# ") }
    return Changelog(header, buildVersions(lines), buildReferences(lines))
}

private fun buildVersions(lines: List<String>): List<Version> {
    val versions: Map<String, List<String>> =
        lines
            .filter(String::isNotBlank)
            .filter { line: String -> line.isNotReference }
            .groupUnder { line: String -> line.startsWith("## ") }
    return versions.map { (value: String, items: List<String>) ->
        Version(value, buildGroups(items))
    }
}

private fun buildGroups(lines: List<String>): List<Group> {
    val groups: Map<String, List<String>> =
        lines.filter(String::isNotBlank).groupUnder { line: String -> line.startsWith("### ") }
    return groups
        .map { (value: String, items: List<String>) -> Group(value, buildItems(items)) }
        .sortedBy(Group::value)
}

private fun List<String>.groupUnder(isHeader: (String) -> Boolean): Map<String, List<String>> =
    buildMap {
        for (line: String in this@groupUnder) {
            if (isHeader(line)) {
                put(line, getOrDefault(line, emptyList()))
            } else {
                val key: String? = keys.lastOrNull()
                if (key != null) put(key, getOrDefault(key, emptyList()) + line)
            }
        }
    }

private fun buildReferences(lines: List<String>): List<Reference> {
    val index: Int = lines.indexOfLast { line: String -> line.startsWith("[Unreleased]:") }
    if (index == -1) return emptyList()
    val references: List<Reference> =
        lines
            .subList(index + 1, lines.lastIndex)
            .filter(String::isNotBlank)
            .map(::Reference)
            .sortedByDescending { reference: Reference -> GradleVersion(reference.version) }
    return listOf(Reference(lines[index])) + references
}

private fun buildItems(lines: List<String>): List<Item> =
    lines.filter(String::isNotBlank).filterNot { line: String -> line.startsWith("#") }.map(::Item)

private val String.isNotReference: Boolean
    get() = !Regex("""^(\[.*]:)""").containsMatchIn(this)
