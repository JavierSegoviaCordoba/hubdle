package com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull

internal data class PenpotMaterial3Config(
    /** Penpot token name → Material slot, for the names that don't match by themselves. */
    val colors: Map<String, String> = emptyMap(),
    val typography: Map<String, String> = emptyMap(),
    val shapes: Map<String, String> = emptyMap(),
)

internal data class PenpotGeneratorConfig(
    val packageName: String,
    val name: String,
    /** `private`, `internal` or `public`: the visibility of the token values. */
    val tokenVisibility: String = "private",
    val material3: PenpotMaterial3Config? = null,
)

internal data class PenpotGeneratedCode(
    val fileName: String,
    val content: String,
    val warnings: List<String>,
)

internal class PenpotGenerationException(message: String) : RuntimeException(message)

private fun fail(message: String): Nothing = throw PenpotGenerationException(message)

/** What a Penpot token becomes in Compose. */
private enum class Kind(val kotlinType: String) {
    Color("Color"),
    Dp("Dp"),
    Sp("TextUnit"),
    FontWeight("FontWeight"),
    FontFamily("FontFamily"),
    TextUnit("TextUnit"),
    Float("Float"),
    TextStyle("TextStyle"),
    Shadow("Shadow"),
    TextDecoration("TextDecoration");

    companion object {
        fun of(type: String): Kind? =
            when (type) {
                "color" -> Color
                "spacing",
                "sizing",
                "dimension",
                "borderRadius",
                "borderWidth" -> Dp
                "fontSizes" -> Sp
                "fontWeights" -> FontWeight
                "fontFamilies" -> FontFamily
                "letterSpacing",
                "lineHeights" -> TextUnit
                "opacity",
                "number",
                "rotation" -> Float
                "typography" -> TextStyle
                "shadow" -> Shadow
                "textDecoration" -> TextDecoration
                else -> null
            }
    }
}

private val ReferenceRegex = Regex("""^\{([^{}]+)}$""")

private object Imports {
    const val Color = "androidx.compose.ui.graphics.Color"
    const val Shadow = "androidx.compose.ui.graphics.shadow.Shadow"
    const val Dp = "androidx.compose.ui.unit.Dp"
    const val DpExt = "androidx.compose.ui.unit.dp"
    const val DpOffset = "androidx.compose.ui.unit.DpOffset"
    const val TextUnit = "androidx.compose.ui.unit.TextUnit"
    const val Sp = "androidx.compose.ui.unit.sp"
    const val Em = "androidx.compose.ui.unit.em"
    const val FontWeight = "androidx.compose.ui.text.font.FontWeight"
    const val FontFamily = "androidx.compose.ui.text.font.FontFamily"
    const val TextStyle = "androidx.compose.ui.text.TextStyle"
    const val TextDecoration = "androidx.compose.ui.text.style.TextDecoration"
    const val Composable = "androidx.compose.runtime.Composable"
    const val CompositionLocalProvider = "androidx.compose.runtime.CompositionLocalProvider"
    const val Immutable = "androidx.compose.runtime.Immutable"
    const val ProvidableCompositionLocal = "androidx.compose.runtime.ProvidableCompositionLocal"
    const val ReadOnlyComposable = "androidx.compose.runtime.ReadOnlyComposable"
    const val Remember = "androidx.compose.runtime.remember"
    const val StaticCompositionLocalOf = "androidx.compose.runtime.staticCompositionLocalOf"
    const val IsSystemInDarkTheme = "androidx.compose.foundation.isSystemInDarkTheme"
    const val RoundedCornerShape = "androidx.compose.foundation.shape.RoundedCornerShape"
    const val MaterialTheme = "androidx.compose.material3.MaterialTheme"
    const val LightColorScheme = "androidx.compose.material3.lightColorScheme"
    const val DarkColorScheme = "androidx.compose.material3.darkColorScheme"
    const val Typography = "androidx.compose.material3.Typography"
    const val Shapes = "androidx.compose.material3.Shapes"
}

private val Material3ColorSlots: List<String> =
    listOf(
        "primary",
        "onPrimary",
        "primaryContainer",
        "onPrimaryContainer",
        "inversePrimary",
        "secondary",
        "onSecondary",
        "secondaryContainer",
        "onSecondaryContainer",
        "tertiary",
        "onTertiary",
        "tertiaryContainer",
        "onTertiaryContainer",
        "background",
        "onBackground",
        "surface",
        "onSurface",
        "surfaceVariant",
        "onSurfaceVariant",
        "surfaceTint",
        "inverseSurface",
        "inverseOnSurface",
        "error",
        "onError",
        "errorContainer",
        "onErrorContainer",
        "outline",
        "outlineVariant",
        "scrim",
        "surfaceBright",
        "surfaceContainer",
        "surfaceContainerHigh",
        "surfaceContainerHighest",
        "surfaceContainerLow",
        "surfaceContainerLowest",
        "surfaceDim",
        "primaryFixed",
        "primaryFixedDim",
        "onPrimaryFixed",
        "onPrimaryFixedVariant",
        "secondaryFixed",
        "secondaryFixedDim",
        "onSecondaryFixed",
        "onSecondaryFixedVariant",
        "tertiaryFixed",
        "tertiaryFixedDim",
        "onTertiaryFixed",
        "onTertiaryFixedVariant",
    )

private val Material3TypographySlots: List<String> =
    listOf("display", "headline", "title", "body", "label")
        .flatMap { style -> listOf("Large", "Medium", "Small").map { size -> "$style$size" } }
        .let { slots -> slots + slots.map { "${it}Emphasized" } }

private val Material3ShapeSlots: List<String> =
    listOf(
        "extraSmall",
        "small",
        "medium",
        "large",
        "largeIncreased",
        "extraLarge",
        "extraLargeIncreased",
        "extraExtraLarge",
    )

/**
 * The Penpot group whose tokens fill the Material 3 slots by their exact names, as
 * `material.color.surface-container-low`, `material.type.display-large` or
 * `material.shape.extra-small`, before the tokens whose names only look like a slot.
 */
private const val Material3Group: String = "material"

/** A token as a theme sees it: the token Penpot resolves for that theme, and where it goes. */
private data class ThemeToken(
    val token: PenpotToken,
    val kind: Kind,
    val group: String,
    val property: String,
)

/** A Penpot theme group, as `Mode` with `Light` and `Dark`: one parameter of the composable. */
private data class ThemeGroup(val name: String, val themes: List<PenpotTheme>)

/**
 * One theme selected in each group, with the sets they enable in Penpot's set order, which is how
 * Penpot resolves a token that several sets have: the last set wins.
 */
private data class Combination(
    val themes: List<PenpotTheme>,
    val sets: List<String>,
    val sourceSets: List<String>,
) {
    val label: String = themes.joinToString(" + ") { "`${it.name}`" }
}

/** The instances of a token class: [relevant] are the indexes of the groups that change it. */
private data class ClassInstances(
    val relevant: List<Int>,
    val dependsOnFonts: Boolean,
    val arguments: Map<List<PenpotTheme>, String>,
)

/**
 * Generates one Kotlin file with the Compose theme of a Penpot file:
 * - the token values, `private` by default, named by set and token (`ColorLightColorPrimary`);
 * - one class per token group (`KnorvicColor`), with one instance per combination of the themes
 *   that change it;
 * - one enum per Penpot theme group (`KnorvicMode`);
 * - a `KnorvicTheme` object to read them (`KnorvicTheme.color.primary`), and a `KnorvicTheme {}`
 *   composable that provides them, with one parameter per theme group and one `FontFamily`
 *   parameter per font family;
 * - with Material 3, the composable also provides `MaterialTheme` from the matching tokens.
 */
internal class PenpotComposeGenerator(
    private val tokens: PenpotTokens,
    private val config: PenpotGeneratorConfig,
) {

    private val warnings: MutableList<String> = mutableListOf()
    private val imports: MutableSet<String> = sortedSetOf()

    private val name: String = config.name.toPascalName()
    private val fontsClass: String = "${name}FontFamilies"

    private val allTokens: List<PenpotToken> = tokens.sets.values.flatten()

    private val themes: List<PenpotTheme> =
        tokens.themes.ifEmpty {
            listOf(PenpotTheme(name = "Default", group = "", sets = tokens.sets.keys.toList()))
        }

    private val themeGroups: List<ThemeGroup> =
        themes.groupBy { it.group }.map { (group, list) -> ThemeGroup(name = group, themes = list) }

    private val combinations: List<Combination> =
        themeGroups
            .fold(listOf(emptyList<PenpotTheme>())) { selections, group ->
                selections.flatMap { selected -> group.themes.map { selected + it } }
            }
            .map { selected ->
                val sets: List<String> =
                    tokens.sets.keys.filter { set -> selected.any { set in it.sets } }
                Combination(
                    themes = selected,
                    sets = sets,
                    sourceSets =
                        tokens.sets.keys.filter { set ->
                            set !in sets && selected.any { set in it.sourceSets }
                        },
                )
            }

    private val families: Map<String, String> by lazy {
        val names: List<String> = allTokens.flatMap { token ->
            when (token.type) {
                "fontFamilies" -> listOfNotNull(familyNameOrNull(token.value))
                "typography" ->
                    listOfNotNull(
                        (token.value as? JsonObject)?.get("fontFamilies")?.let(::familyNameOrNull)
                    )
                else -> emptyList()
            }
        }
        names.distinct().sorted().associateWith { it.toCamelName() }
    }

    private val usedBases: MutableSet<PenpotToken> = linkedSetOf()

    fun generate(): PenpotGeneratedCode {
        val themeTokens: Map<Combination, List<ThemeToken>> =
            combinations.associateWith(::themeTokens)
        val groups: Map<String, Map<String, Kind>> = checkGroups(themeTokens)
        if (groups.isEmpty()) fail("The Penpot file has no tokens that Compose can use")
        checkNames(groups)

        // Top-level values initialize in file order, so the token values go before the theme
        // instances that read them, and each token value after the ones it references.
        val classInstances: Map<String, ClassInstances> =
            groups.keys.associateWith { group -> classInstances(group, themeTokens) }
        val instances: String = buildString { appendInstances(classInstances) }
        val body: String = buildString {
            appendThemeObject(groups)
            appendThemeEnums()
            appendTheme(themeTokens, classInstances)
            appendGroupClasses(groups)
            appendLocals(groups)
            if (families.isNotEmpty()) appendFontsClass()
            appendBases()
            append(instances)
        }

        val content: String = buildString {
            appendLine("// Generated by Hubdle from the Penpot tokens. Do not edit it.")
            appendLine()
            if (config.packageName.isNotBlank()) {
                appendLine("package ${config.packageName}")
                appendLine()
            }
            imports.forEach { appendLine("import $it") }
            appendLine()
            append(body)
        }
        return PenpotGeneratedCode(
            fileName = "${name}Theme.kt",
            content = content.trimEnd() + "\n",
            warnings = warnings.toList(),
        )
    }

    // region themes

    private fun themeTokens(combination: Combination): List<ThemeToken> {
        val resolved: MutableMap<String, PenpotToken> = linkedMapOf()
        for (set in combination.sets) {
            for (token in tokens.sets[set].orEmpty()) {
                val previous: PenpotToken? = resolved[token.name]
                if (previous != null) checkOverride(combination, previous, token)
                resolved[token.name] = token
            }
        }
        return resolved.values.mapNotNull { token ->
            val kind: Kind = kindOrWarn(token) ?: return@mapNotNull null
            val path: List<String> = token.name.split(".")
            if (path.size < 2) {
                fail(
                    "The Penpot token `${token.name}` of `${token.set}` has no group: name it " +
                        "with a group first, as `color.${token.name}`"
                )
            }
            val numbered: String? = path.firstOrNull { it.first().isDigit() }
            if (numbered != null) {
                fail(
                    "The Penpot token `${token.name}` of `${token.set}` has a name that starts " +
                        "with a number, `$numbered`: rename it in Penpot, as `space.md` " +
                        "instead of `space.4`"
                )
            }
            ThemeToken(
                token = token,
                kind = kind,
                group = path.first(),
                property = path.drop(1).joinToString(".").toCamelName(),
            )
        }
    }

    /**
     * Penpot resolves a token that several active sets have by set order, whatever their types, but
     * a Compose property has a single type.
     */
    private fun checkOverride(combination: Combination, previous: PenpotToken, token: PenpotToken) {
        if (previous.type == token.type) return
        fun themesOf(set: String): String =
            combination.themes.filter { set in it.sets }.joinToString(" and ") { "`${it.name}`" }
        fail(
            "The Penpot token `${token.name}` is a `${previous.type}` in `${previous.set}` " +
                "(theme ${themesOf(previous.set)}) and a `${token.type}` in `${token.set}` " +
                "(theme ${themesOf(token.set)}), which are selected together " +
                "(${combination.label}): give both the same type, or different names"
        )
    }

    private val warnedTypes: MutableSet<String> = mutableSetOf()

    private fun kindOrWarn(token: PenpotToken): Kind? {
        val kind: Kind? = Kind.of(token.type)
        if (kind == null && warnedTypes.add("${token.type}:${token.name}")) {
            warnings +=
                "The Penpot token `${token.name}` is skipped: Compose has no type for " +
                    "`${token.type}` tokens"
        }
        return kind
    }

    /** The properties of each group, which every theme must have, with the same kind. */
    private fun checkGroups(
        themeTokens: Map<Combination, List<ThemeToken>>
    ): Map<String, Map<String, Kind>> {
        val groups: MutableMap<String, MutableMap<String, Kind>> = sortedMapOf()
        themeTokens.forEach { (combination, list) ->
            list
                .groupBy { it.group to it.property }
                .filterValues { it.size > 1 }
                .forEach { (key, clashing) ->
                    fail(
                        "The Penpot tokens ${clashing.joinToString { "`${it.token.name}`" }} " +
                            "of the themes ${combination.label} have the same Kotlin name " +
                            "`${key.first}.${key.second}`"
                    )
                }
            list.forEach { themeToken ->
                val properties = groups.getOrPut(themeToken.group) { sortedMapOf() }
                val previous: Kind? = properties.put(themeToken.property, themeToken.kind)
                if (previous != null && previous != themeToken.kind) {
                    fail(
                        "The Penpot token `${themeToken.token.name}` is a `${previous.kotlinType}`" +
                            " in some themes and a `${themeToken.kind.kotlinType}` in " +
                            combination.label
                    )
                }
            }
        }
        themeTokens.forEach { (combination, list) ->
            val present: Set<Pair<String, String>> = list.map { it.group to it.property }.toSet()
            val missing: List<String> = groups.flatMap { (group, properties) ->
                properties.keys.filter { (group to it) !in present }.map { "$group.$it" }
            }
            if (missing.isNotEmpty()) {
                fail(
                    "The Penpot themes ${combination.label} have no tokens for " +
                        "${missing.joinToString()}, which other themes have"
                )
            }
        }
        return groups
    }

    /** The generated names that must not clash, at the top level and in the composable. */
    private fun checkNames(groups: Map<String, Map<String, Kind>>) {
        val topLevel: List<Pair<String, String>> =
            listOf("${name}Theme" to "the theme", fontsClass to "the font families class") +
                groups.keys.map { groupClass(it) to "the `$it` token class" } +
                themeGroups.map { enumName(it) to "the `${it.name}` theme enum" }
        val composable: List<Pair<String, String>> =
            listOf("content" to "the content", "fontFamilies" to "the font families") +
                families.map { (family, parameter) -> parameter to "the `$family` font family" } +
                themeGroups.map { parameter(it) to "the `${it.name}` theme group" } +
                groups.keys.map { groupProperty(it).removeSurrounding("`") to "the `$it` tokens" }
        listOf(topLevel, composable).forEach { names ->
            names
                .groupBy({ it.first }, { it.second })
                .filterValues { it.size > 1 }
                .forEach { (kotlinName, owners) ->
                    fail(
                        "${owners.joinToString(" and ").replaceFirstChar(Char::uppercaseChar)} " +
                            "have the same Kotlin name `$kotlinName`: rename one in Penpot"
                    )
                }
        }
    }

    /**
     * Each token class has one instance per combination of the theme groups that change it, so a
     * class that only the `Mode` group changes has a `Light` and a `Dark` instance, whatever the
     * other groups are.
     */
    private fun classInstances(
        group: String,
        themeTokens: Map<Combination, List<ThemeToken>>,
    ): ClassInstances {
        val groupTokens: Map<Combination, List<ThemeToken>> = themeTokens.mapValues { (_, list) ->
            list.filter { it.group == group }.sortedBy { it.property }
        }
        val arguments: Map<Combination, String> = groupTokens.mapValues { (_, list) ->
            list.joinToString(separator = "") {
                "    ${it.property} = ${reference(it.token, it.kind)},\n"
            }
        }
        val relevant: List<Int> =
            themeGroups.indices.filter { index ->
                combinations.any { first ->
                    combinations.any { second ->
                        first.themes.indices.all {
                            it == index || first.themes[it] == second.themes[it]
                        } && arguments[first] != arguments[second]
                    }
                }
            }
        val byRelevantThemes: Map<List<PenpotTheme>, String> =
            combinations
                .groupBy { combination -> relevant.map { combination.themes[it] } }
                .mapValues { (_, list) -> arguments.getValue(list.first()) }
        return ClassInstances(
            relevant = relevant,
            dependsOnFonts =
                groupTokens.values.any { list -> list.any { dependsOnFonts(it.token) } },
            arguments = byRelevantThemes,
        )
    }

    // endregion

    // region emission

    private fun groupClass(group: String): String = "$name${group.toPascalName()}"

    private fun groupProperty(group: String): String = group.toCamelName()

    private fun local(group: String): String = "Local${groupClass(group)}"

    private fun enumName(group: ThemeGroup): String =
        if (group.name.isEmpty()) "${name}ThemeVariant" else "$name${group.name.toPascalName()}"

    private fun parameter(group: ThemeGroup): String =
        if (group.name.isEmpty()) "variant" else group.name.toCamelName().removeSurrounding("`")

    private fun themeEntry(theme: PenpotTheme): String = theme.name.toPascalName()

    private fun instanceName(selected: List<PenpotTheme>, group: String): String =
        selected.joinToString("") { themeEntry(it) }.ifEmpty { "Default" } + groupClass(group)

    private fun StringBuilder.appendThemeObject(groups: Map<String, Map<String, Kind>>) {
        imports += listOf(Imports.Composable, Imports.ReadOnlyComposable)
        val example: String = "${name}Theme.${groupProperty(groups.keys.first())}"
        appendLine("/** The tokens of the theme that `${name}Theme {}` provides, as `$example`. */")
        appendLine("public object ${name}Theme {")
        groups.keys.forEach { group ->
            appendLine()
            appendLine("    public val ${groupProperty(group)}: ${groupClass(group)}")
            appendLine("        @Composable @ReadOnlyComposable get() = ${local(group)}.current")
        }
        appendLine("}")
        appendLine()
    }

    private fun StringBuilder.appendThemeEnums() {
        themeGroups.forEach { group ->
            val what: String =
                if (group.name.isEmpty()) "The $name themes" else "The $name `${group.name}` themes"
            appendLine("/** $what, as Penpot names them. */")
            appendLine("public enum class ${enumName(group)} {")
            group.themes.forEach { appendLine("    ${themeEntry(it)},") }
            appendLine("}")
            appendLine()
        }
    }

    private fun ThemeGroup.isLightDark(): Boolean =
        themes.map { it.name.lowercase() }.toSet() == setOf("light", "dark")

    private fun defaultOf(group: ThemeGroup): String {
        val enum: String = enumName(group)
        return if (group.isLightDark()) {
            imports += Imports.IsSystemInDarkTheme
            val dark: String = themeEntry(group.themes.first { it.name.equals("dark", true) })
            val light: String = themeEntry(group.themes.first { it.name.equals("light", true) })
            "if (isSystemInDarkTheme()) $enum.$dark else $enum.$light"
        } else {
            "$enum.${themeEntry(group.themes.first())}"
        }
    }

    /** A `when` on the [relevant] theme groups, nested, with [leaf] for each selection. */
    private fun selection(
        relevant: List<Int>,
        indent: String,
        selected: List<PenpotTheme> = emptyList(),
        leaf: (List<PenpotTheme>) -> String,
    ): String {
        val index: Int = relevant.firstOrNull() ?: return leaf(selected)
        val group: ThemeGroup = themeGroups[index]
        return buildString {
            appendLine("when (${parameter(group)}) {")
            group.themes.forEach { theme ->
                val branch: String =
                    selection(relevant.drop(1), "$indent    ", selected + theme, leaf)
                appendLine("$indent    ${enumName(group)}.${themeEntry(theme)} -> $branch")
            }
            append("$indent}")
        }
    }

    private fun StringBuilder.appendTheme(
        themeTokens: Map<Combination, List<ThemeToken>>,
        classInstances: Map<String, ClassInstances>,
    ) {
        imports += listOf(Imports.Composable, Imports.CompositionLocalProvider)
        val parameters: String = themeGroups.joinToString(" and ") { "[${parameter(it)}]" }
        appendLine("/**")
        appendLine(
            " * Provides the $name tokens of $parameters to [content], read with `${name}Theme`."
        )
        if (families.isNotEmpty()) {
            appendLine(" *")
            appendLine(" * Penpot only knows the font family names, so each family is a parameter.")
            appendLine(" *")
            families.forEach { (family, parameter) ->
                appendLine(" * @param $parameter the `$family` font family.")
            }
        }
        appendLine(" */")
        appendLine("@Composable")
        appendLine("public fun ${name}Theme(")
        families.forEach { (_, parameter) ->
            imports += Imports.FontFamily
            appendLine("    $parameter: FontFamily,")
        }
        themeGroups.forEach { group ->
            appendLine("    ${parameter(group)}: ${enumName(group)} = ${defaultOf(group)},")
        }
        appendLine("    content: @Composable () -> Unit,")
        appendLine(") {")
        if (families.isNotEmpty()) {
            imports += Imports.Remember
            val arguments: String = families.values.joinToString { "$it = $it" }
            appendLine(
                "    val fontFamilies: $fontsClass = remember(${families.values.joinToString()}) {"
            )
            appendLine("        $fontsClass($arguments)")
            appendLine("    }")
        }
        classInstances.forEach { (group, instances) ->
            val local: String = groupProperty(group).removeSurrounding("`")
            val type: String = groupClass(group)
            if (instances.dependsOnFonts) {
                imports += Imports.Remember
                val keys: String =
                    (instances.relevant.map { parameter(themeGroups[it]) } + "fontFamilies")
                        .joinToString()
                val value: String =
                    selection(instances.relevant, indent = "        ") { selected ->
                        val function: String =
                            instanceName(selected, group).replaceFirstChar(Char::lowercaseChar)
                        "$function(fontFamilies)"
                    }
                appendLine("    val $local: $type = remember($keys) {")
                appendLine("        $value")
                appendLine("    }")
            } else {
                val value: String =
                    selection(instances.relevant, indent = "    ") { instanceName(it, group) }
                appendLine("    val $local: $type = $value")
            }
        }
        appendLine("    CompositionLocalProvider(")
        classInstances.keys.forEach { group ->
            appendLine(
                "        ${local(group)} provides ${groupProperty(group).removeSurrounding("`")},"
            )
        }
        appendLine("    ) {")
        val material3: PenpotMaterial3Config? = config.material3
        if (material3 != null) appendMaterial3(material3, themeTokens)
        else appendLine("        content()")
        appendLine("    }")
        appendLine("}")
        appendLine()
    }

    private fun StringBuilder.appendGroupClasses(groups: Map<String, Map<String, Kind>>) {
        imports += Imports.Immutable
        groups.forEach { (group, properties) ->
            appendLine("/** The `$group` tokens of a $name theme. */")
            appendLine("@Immutable")
            appendLine("public class ${groupClass(group)} internal constructor(")
            properties.forEach { (property, kind) ->
                importsFor(kind)
                appendLine("    public val $property: ${kind.kotlinType},")
            }
            appendLine(")")
            appendLine()
        }
    }

    private fun StringBuilder.appendInstances(classInstances: Map<String, ClassInstances>) {
        classInstances.forEach { (group, instances) ->
            instances.arguments.forEach { (selected, arguments) ->
                val type: String = groupClass(group)
                val instance: String = instanceName(selected, group)
                if (instances.dependsOnFonts) {
                    val function: String = instance.replaceFirstChar(Char::lowercaseChar)
                    appendLine("private fun $function(fonts: $fontsClass): $type = $type(")
                } else {
                    appendLine("private val $instance: $type = $type(")
                }
                append(arguments)
                appendLine(")")
                appendLine()
            }
        }
    }

    private fun StringBuilder.appendLocals(groups: Map<String, Map<String, Kind>>) {
        imports += listOf(Imports.ProvidableCompositionLocal, Imports.StaticCompositionLocalOf)
        groups.keys.forEach { group ->
            val type: String = groupClass(group)
            appendLine("private val ${local(group)}: ProvidableCompositionLocal<$type> =")
            appendLine(
                "    staticCompositionLocalOf { error(\"Wrap the content in ${name}Theme {} to read $type\") }"
            )
            appendLine()
        }
    }

    private fun StringBuilder.appendFontsClass() {
        imports += Imports.FontFamily
        val visibility: String = config.tokenVisibility
        appendLine("$visibility class $fontsClass(")
        families.values.forEach { appendLine("    public val $it: FontFamily,") }
        appendLine(")")
        appendLine()
    }

    /** The token values the themes use, and the ones they reference, in Penpot's order. */
    private fun StringBuilder.appendBases() {
        val visibility: String = config.tokenVisibility
        val emitted: MutableSet<PenpotToken> = mutableSetOf()
        var pending: List<PenpotToken> = usedBases.toList()
        val declarations: MutableMap<PenpotToken, String> = mutableMapOf()
        while (pending.isNotEmpty()) {
            pending.forEach { token ->
                if (emitted.add(token)) {
                    val kind: Kind = Kind.of(token.type) ?: return@forEach
                    importsFor(kind)
                    val expression: String = expression(token, kind)
                    val base: String = baseName(token)
                    declarations[token] =
                        if (dependsOnFonts(token)) {
                            "$visibility fun ${base.replaceFirstChar(Char::lowercaseChar)}" +
                                "(fonts: $fontsClass): ${kind.kotlinType} =\n    $expression\n"
                        } else {
                            "$visibility val $base: ${kind.kotlinType} =\n    $expression\n"
                        }
                }
            }
            pending = usedBases.filterNot { it in emitted }
        }
        val appended: MutableSet<PenpotToken> = mutableSetOf()
        fun appendInOrder(token: PenpotToken) {
            if (!appended.add(token)) return
            referencesIn(token).filter { it in declarations }.forEach(::appendInOrder)
            append(declarations.getValue(token))
            appendLine()
        }
        allTokens.filter { it in declarations }.forEach(::appendInOrder)
    }

    // endregion

    // region values

    private fun baseName(token: PenpotToken): String =
        token.set.toPascalName() + token.name.toPascalName()

    /** How a theme instance or another token reads [token]. */
    private fun reference(token: PenpotToken, kind: Kind): String {
        if (kind == Kind.FontFamily) return "fonts.${familyParameter(token)}"
        usedBases += token
        val base: String = baseName(token)
        return if (dependsOnFonts(token)) "${base.replaceFirstChar(Char::lowercaseChar)}(fonts)"
        else base
    }

    private fun familyParameter(token: PenpotToken): String {
        val referenced: PenpotToken? = referencedOrNull(token, token.value)
        if (referenced != null) return familyParameter(referenced)
        val family: String =
            familyNameOrNull(token.value)
                ?: fail("The Penpot token `${token.name}` has no font family")
        return families.getValue(family)
    }

    private fun familyNameOrNull(value: JsonElement): String? =
        when (value) {
                is JsonArray -> (value.firstOrNull() as? JsonPrimitive)?.contentOrNull
                is JsonPrimitive -> value.contentOrNull?.takeUnless { ReferenceRegex.matches(it) }
                else -> null
            }
            ?.split(",")
            ?.first()
            ?.trim()
            ?.removeSurrounding("\"")
            ?.removeSurrounding("'")

    private val fontsDependency: MutableMap<PenpotToken, Boolean> = mutableMapOf()

    private fun dependsOnFonts(token: PenpotToken): Boolean =
        fontsDependency[token]
            ?: run {
                fontsDependency[token] = false
                val hasFamily: Boolean =
                    token.type == "fontFamilies" ||
                        (token.type == "typography" &&
                            (token.value as? JsonObject)?.containsKey("fontFamilies") == true)
                val result: Boolean = hasFamily || referencesIn(token).any { dependsOnFonts(it) }
                fontsDependency[token] = result
                result
            }

    private fun referencesIn(token: PenpotToken): List<PenpotToken> {
        fun collect(element: JsonElement): List<PenpotToken> =
            when (element) {
                is JsonPrimitive -> listOfNotNull(referencedOrNull(token, element))
                is JsonArray -> element.flatMap(::collect)
                is JsonObject -> element.values.flatMap(::collect)
            }
        return collect(token.value)
    }

    /** The token that [value] references from [from], as the themes that use it resolve it. */
    private fun referencedOrNull(from: PenpotToken, value: JsonElement): PenpotToken? {
        val text: String = (value as? JsonPrimitive)?.contentOrNull ?: return null
        if (!text.contains("{")) return null
        val referenced: String =
            ReferenceRegex.find(text.trim())?.groupValues?.get(1)?.trim()
                ?: fail(
                    "The Penpot token `${from.name}` of `${from.set}` has the expression " +
                        "`$text`, and only plain references, as `{color.primary}`, are supported"
                )
        val orders: List<List<String>> =
            combinations
                .filter { from.set in it.sets }
                .map { combination ->
                    tokens.sets.keys.filter {
                        it in combination.sourceSets || it in combination.sets
                    }
                }
                .ifEmpty { listOf(tokens.sets.keys.toList()) }
        val candidates: Set<PenpotToken> =
            orders
                .map { sets ->
                    sets
                        .flatMap { set -> tokens.sets[set].orEmpty() }
                        .lastOrNull { it.name == referenced }
                        ?: fail(
                            "The Penpot token `${from.name}` of `${from.set}` references " +
                                "`{$referenced}`, which doesn't exist"
                        )
                }
                .toSet()
        return candidates.singleOrNull()
            ?: fail(
                "The Penpot token `${from.name}` of `${from.set}` references `{$referenced}`, " +
                    "which is a different token in each theme " +
                    "(${candidates.joinToString { "`${it.set}`" }})"
            )
    }

    private fun expression(token: PenpotToken, kind: Kind): String =
        expression(token = token, kind = kind, value = token.value, what = token.name)

    private fun expression(
        token: PenpotToken,
        kind: Kind,
        value: JsonElement,
        what: String,
    ): String {
        val referenced: PenpotToken? = referencedOrNull(token, value)
        if (referenced != null) {
            val referencedKind: Kind? = Kind.of(referenced.type)
            if (referencedKind != kind) {
                fail(
                    "`$what` of the Penpot token `${token.name}` references " +
                        "`${referenced.name}`, a `${referenced.type}` token"
                )
            }
            return reference(referenced, kind)
        }
        return when (kind) {
            Kind.Color -> color(value.text(what))
            Kind.Dp -> "${number(value.text(what), what, units = setOf("px"))}.dp"
            Kind.Sp -> "${number(value.text(what), what, units = setOf("px"))}.sp"
            Kind.FontWeight -> "FontWeight(${fontWeight(value.text(what), what)})"
            Kind.FontFamily -> "fonts.${familyParameter(token)}"
            Kind.TextUnit -> textUnit(value.text(what), what)
            Kind.Float -> float(value.text(what), what)
            Kind.TextStyle -> textStyle(token, value)
            Kind.Shadow -> shadow(token, value)
            Kind.TextDecoration -> textDecoration(value.text(what), what)
        }
    }

    private fun JsonElement.text(what: String): String =
        (this as? JsonPrimitive)?.contentOrNull?.trim()
            ?: fail("The value of `$what` is not a single value: $this")

    private fun color(text: String): String {
        imports += Imports.Color
        val argb: Long = parseColorOrNull(text) ?: fail("`$text` is not a color Hubdle can read")
        return "Color(0x${argb.toString(16).uppercase().padStart(8, '0')})"
    }

    private fun number(text: String, what: String, units: Set<String> = emptySet()): String {
        val unit: String? = units.firstOrNull { text.endsWith(it) }
        val raw: String = if (unit != null) text.removeSuffix(unit).trim() else text
        val number: Double = raw.toDoubleOrNull() ?: fail("`$text` of `$what` is not a number")
        return number.literal()
    }

    private fun Double.literal(): String =
        if (this % 1.0 == 0.0 && kotlin.math.abs(this) < Int.MAX_VALUE) "${toInt()}"
        else toBigDecimal().stripTrailingZeros().toPlainString()

    private fun float(text: String, what: String): String {
        val value: Double =
            if (text.endsWith("%")) (number(text.removeSuffix("%"), what).toDouble() / 100)
            else number(text, what).toDouble()
        return "${value.toBigDecimal().stripTrailingZeros().toPlainString()}f"
    }

    private fun fontWeight(text: String, what: String): String =
        text.toIntOrNull()?.toString()
            ?: when (text.lowercase().replace("-", "").replace(" ", "")) {
                "thin",
                "hairline" -> "100"
                "extralight",
                "ultralight" -> "200"
                "light" -> "300"
                "regular",
                "normal" -> "400"
                "medium" -> "500"
                "semibold",
                "demibold" -> "600"
                "bold" -> "700"
                "extrabold",
                "ultrabold" -> "800"
                "black",
                "heavy" -> "900"
                else -> fail("`$text` of `$what` is not a font weight")
            }

    /** A unitless number or a percentage is relative to the font size, pixels are `sp`. */
    private fun textUnit(text: String, what: String): String =
        when {
            text.endsWith("%") -> {
                imports += Imports.Em
                val value: Double = number(text.removeSuffix("%"), what).toDouble() / 100
                "${value.toBigDecimal().stripTrailingZeros().toPlainString()}.em"
            }
            text.endsWith("px") -> {
                imports += Imports.Sp
                "${number(text, what, units = setOf("px"))}.sp"
            }
            text.toDoubleOrNull() == 0.0 -> {
                imports += Imports.Sp
                "0.sp"
            }
            else -> {
                imports += Imports.Em
                "${number(text, what)}.em"
            }
        }

    private fun textDecoration(text: String, what: String): String {
        imports += Imports.TextDecoration
        return when (text.lowercase()) {
            "underline" -> "TextDecoration.Underline"
            "line-through",
            "strike-through",
            "strikethrough" -> "TextDecoration.LineThrough"
            "none" -> "TextDecoration.None"
            else -> fail("`$text` of `$what` is not a text decoration")
        }
    }

    private fun textStyle(token: PenpotToken, value: JsonElement): String {
        imports += Imports.TextStyle
        val fields: JsonObject =
            value as? JsonObject
                ?: fail("The Penpot typography `${token.name}` is not a composite value: $value")
        val arguments: MutableList<String> = mutableListOf()
        fields["fontFamilies"]?.let { family ->
            val referenced: PenpotToken? = referencedOrNull(token, family)
            val parameter: String =
                if (referenced != null) familyParameter(referenced)
                else
                    familyNameOrNull(family)?.let(families::getValue)
                        ?: fail("The Penpot typography `${token.name}` has no font family")
            arguments += "fontFamily = fonts.$parameter"
        }
        fun field(key: String, argument: String, kind: Kind) {
            val field: JsonElement = fields[key] ?: return
            importsFor(kind)
            arguments += "$argument = ${expression(token, kind, field, "$key of ${token.name}")}"
        }
        field("fontSizes", "fontSize", Kind.Sp)
        field("fontWeights", "fontWeight", Kind.FontWeight)
        field("lineHeights", "lineHeight", Kind.TextUnit)
        field("letterSpacing", "letterSpacing", Kind.TextUnit)
        field("textDecoration", "textDecoration", Kind.TextDecoration)
        val known: Set<String> =
            setOf(
                "fontFamilies",
                "fontSizes",
                "fontWeights",
                "lineHeights",
                "letterSpacing",
                "textDecoration",
            )
        fields.keys
            .filterNot { it in known }
            .forEach { key ->
                warnings += "`$key` of the Penpot typography `${token.name}` is skipped"
            }
        return "TextStyle(${arguments.joinToString()})"
    }

    private fun shadow(token: PenpotToken, value: JsonElement): String {
        imports += listOf(Imports.Shadow, Imports.DpOffset, Imports.Dp, Imports.DpExt)
        val layers: List<JsonElement> = if (value is JsonArray) value.toList() else listOf(value)
        val layer: JsonObject =
            layers.singleOrNull() as? JsonObject
                ?: fail(
                    "The Penpot shadow `${token.name}` has ${layers.size} layers, and a Compose " +
                        "`Shadow` is a single one: use one token per shadow"
                )
        if ((layer["inset"] as? JsonPrimitive)?.booleanOrNull == true) {
            warnings +=
                "The Penpot shadow `${token.name}` is inset: draw it with `Modifier.innerShadow`"
        }
        fun dp(key: String): String {
            val field: JsonElement = layer[key] ?: return "0.dp"
            return expression(token, Kind.Dp, field, "$key of ${token.name}")
        }
        val colorField: JsonElement =
            layer["color"] ?: fail("The Penpot shadow `${token.name}` has no color")
        val color: String = expression(token, Kind.Color, colorField, "color of ${token.name}")
        return "Shadow(radius = ${dp("blur")}, color = $color, spread = ${dp("spread")}, " +
            "offset = DpOffset(x = ${dp("offsetX")}, y = ${dp("offsetY")}))"
    }

    private fun importsFor(kind: Kind) {
        imports +=
            when (kind) {
                Kind.Color -> listOf(Imports.Color)
                Kind.Dp -> listOf(Imports.Dp, Imports.DpExt)
                Kind.Sp -> listOf(Imports.TextUnit, Imports.Sp)
                Kind.FontWeight -> listOf(Imports.FontWeight)
                Kind.FontFamily -> listOf(Imports.FontFamily)
                Kind.TextUnit -> listOf(Imports.TextUnit)
                Kind.Float -> emptyList()
                Kind.TextStyle -> listOf(Imports.TextStyle)
                Kind.Shadow -> listOf(Imports.Shadow)
                Kind.TextDecoration -> listOf(Imports.TextDecoration)
            }
    }

    // endregion

    // region material 3

    private data class Slot(val group: String, val property: String)

    private fun StringBuilder.appendMaterial3(
        material3: PenpotMaterial3Config,
        themeTokens: Map<Combination, List<ThemeToken>>,
    ) {
        imports += Imports.MaterialTheme
        val reference: List<ThemeToken> = themeTokens.getValue(combinations.first())
        val colors: Map<String, Slot> =
            slots("color", "color", Material3ColorSlots, material3.colors, reference) {
                it.kind == Kind.Color
            }
        val typography: Map<String, Slot> =
            slots("typography", "type", Material3TypographySlots, material3.typography, reference) {
                it.kind == Kind.TextStyle
            }
        val shapes: Map<String, Slot> =
            slots("shape", "shape", Material3ShapeSlots, material3.shapes, reference) {
                it.kind == Kind.Dp && it.token.type == "borderRadius"
            }
        fun Slot.read(): String = "${group.toCamelName().removeSurrounding("`")}.$property"
        fun Map<String, Slot>.keys(): String =
            values.map { it.group.toCamelName().removeSurrounding("`") }.distinct().joinToString()

        // The token groups can be `typography` or `shapes` too, so these names are prefixed.
        val arguments: MutableList<String> = mutableListOf()
        if (colors.isNotEmpty()) {
            imports += listOf(Imports.LightColorScheme, Imports.Remember)
            val darkThemes: List<Pair<ThemeGroup, PenpotTheme>> = themeGroups.flatMap { group ->
                group.themes
                    .filter { it.name.contains("dark", ignoreCase = true) }
                    .map { group to it }
            }
            val isDark: String =
                darkThemes.joinToString(" || ") { (group, theme) ->
                    "${parameter(group)} == ${enumName(group)}.${themeEntry(theme)}"
                }
            val keys: String =
                (darkThemes.map { parameter(it.first) }.distinct() + colors.keys()).joinToString()
            fun StringBuilder.appendScheme(scheme: String, indent: String) {
                appendLine("$indent$scheme(")
                colors.forEach { (slot, source) ->
                    appendLine("$indent    $slot = ${source.read()},")
                }
                appendLine("$indent)")
            }
            appendLine("        val materialColorScheme = remember($keys) {")
            if (darkThemes.isEmpty()) {
                appendScheme("lightColorScheme", indent = "            ")
            } else {
                imports += Imports.DarkColorScheme
                appendLine("            if ($isDark) {")
                appendScheme("darkColorScheme", indent = "                ")
                appendLine("            } else {")
                appendScheme("lightColorScheme", indent = "                ")
                appendLine("            }")
            }
            appendLine("        }")
            arguments += "colorScheme = materialColorScheme"
        }
        if (typography.isNotEmpty()) {
            imports += listOf(Imports.Typography, Imports.Remember)
            appendLine("        val materialTypography = remember(${typography.keys()}) {")
            appendLine("            Typography(")
            typography.forEach { (slot, source) ->
                appendLine("                $slot = ${source.read()},")
            }
            appendLine("            )")
            appendLine("        }")
            arguments += "typography = materialTypography"
        }
        if (shapes.isNotEmpty()) {
            imports += listOf(Imports.Shapes, Imports.RoundedCornerShape, Imports.Remember)
            appendLine("        val materialShapes = remember(${shapes.keys()}) {")
            appendLine("            Shapes(")
            shapes.forEach { (slot, source) ->
                appendLine("                $slot = RoundedCornerShape(${source.read()}),")
            }
            appendLine("            )")
            appendLine("        }")
            arguments += "shapes = materialShapes"
        }
        appendLine("        MaterialTheme(${arguments.joinToString()}) { content() }")
    }

    /**
     * Material slot → the token that fills it: the exceptions first, then the `material` tokens
     * named as the slot (`material.<prefix>.<slot>`), then the other tokens by name.
     */
    private fun slots(
        category: String,
        prefix: String,
        slots: List<String>,
        exceptions: Map<String, String>,
        reference: List<ThemeToken>,
        accepts: (ThemeToken) -> Boolean,
    ): Map<String, Slot> {
        val candidates: List<ThemeToken> = reference.filter(accepts)
        val result: MutableMap<String, Slot> = linkedMapOf()
        exceptions.forEach { (tokenName, slot) ->
            if (slot !in slots) {
                fail(
                    "`$slot` is not a Material 3 $category slot; the slots are ${slots.joinToString()}"
                )
            }
            val token: ThemeToken =
                candidates.firstOrNull { it.token.name == tokenName }
                    ?: fail(
                        "The Penpot token `$tokenName` doesn't exist or is not a $category token"
                    )
            result[slot] = Slot(token.group, token.property)
        }
        val excepted: Set<String> = exceptions.keys
        slots
            .filterNot { it in result }
            .forEach { slot ->
                val exact: ThemeToken? = candidates.firstOrNull {
                    it.token.name !in excepted &&
                        it.group == Material3Group &&
                        it.property.removeSurrounding("`") ==
                            "$prefix${slot.replaceFirstChar(Char::uppercaseChar)}"
                }
                if (exact != null) result[slot] = Slot(exact.group, exact.property)
            }
        slots
            .filterNot { it in result }
            .forEach { slot ->
                val matches: List<ThemeToken> = candidates.filter {
                    it.token.name !in excepted &&
                        it.group != Material3Group &&
                        it.property.removeSurrounding("`").expandSizes() == slot
                }
                when {
                    matches.size == 1 -> result[slot] = Slot(matches[0].group, matches[0].property)
                    matches.size > 1 ->
                        fail(
                            "The Penpot tokens ${matches.joinToString { "`${it.token.name}`" }} " +
                                "match the Material 3 $category `$slot`: choose one with an exception"
                        )
                }
            }
        val unmapped: List<String> = slots.filterNot { it in result }
        if (unmapped.isNotEmpty()) {
            warnings +=
                "No Penpot token for the Material 3 $category slots ${unmapped.joinToString()}, " +
                    "which keep Material's defaults"
        }
        return slots.filter { it in result }.associateWith { result.getValue(it) }
    }

    // endregion
}

/** `#RGB`, `#RRGGBB`, `#RRGGBBAA`, `rgb(r, g, b)` and `rgba(r, g, b, a)`, as `0xAARRGGBB`. */
internal fun parseColorOrNull(text: String): Long? {
    val value: String = text.trim()
    if (value.startsWith("#")) {
        val hex: String = value.removePrefix("#")
        val full: String =
            when (hex.length) {
                3,
                4 -> hex.map { "$it$it" }.joinToString("")
                6,
                8 -> hex
                else -> return null
            }
        val rgb: Long = full.take(6).toLongOrNull(16) ?: return null
        val alpha: Long =
            if (full.length == 8) full.substring(6).toLongOrNull(16) ?: return null else 0xFF
        return (alpha shl 24) or rgb
    }
    val match: MatchResult =
        Regex(
                """^rgba?\(\s*([^,\s]+)\s*,\s*([^,\s]+)\s*,\s*([^,\s)]+)\s*(?:,\s*([^,\s)]+)\s*)?\)$"""
            )
            .find(value) ?: return null
    val channels: List<Long> =
        match.groupValues.subList(1, 4).map { it.toDoubleOrNull()?.toLong() ?: return null }
    if (channels.any { it !in 0..255 }) return null
    val alphaText: String = match.groupValues[4]
    val alpha: Long =
        if (alphaText.isEmpty()) 0xFF
        else {
            val fraction: Double =
                if (alphaText.endsWith("%"))
                    (alphaText.removeSuffix("%").toDoubleOrNull() ?: return null) / 100
                else alphaText.toDoubleOrNull() ?: return null
            kotlin.math.round(fraction.coerceIn(0.0, 1.0) * 255).toLong()
        }
    return (alpha shl 24) or (channels[0] shl 16) or (channels[1] shl 8) or channels[2]
}
