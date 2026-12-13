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
    )

private val Material3TypographySlots: List<String> =
    listOf("display", "headline", "title", "body", "label").flatMap { style ->
        listOf("Large", "Medium", "Small").map { size -> "$style$size" }
    }

private val Material3ShapeSlots: List<String> =
    listOf("extraSmall", "small", "medium", "large", "extraLarge")

/** A token as a theme sees it: the token Penpot resolves for that theme, and where it goes. */
private data class ThemeToken(
    val token: PenpotToken,
    val kind: Kind,
    val group: String,
    val property: String,
)

/**
 * Generates one Kotlin file with the Compose theme of a Penpot file:
 * - the token values, `private` by default, named by set and token (`ColorLightColorPrimary`);
 * - one class per token group (`KnorvicColor`) and one instance per Penpot theme;
 * - a `KnorvicTheme` object to read them (`KnorvicTheme.color.primary`), and a `KnorvicTheme {}`
 *   composable that provides them, with one `FontFamily` parameter per font family;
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
    private val variantEnum: String = "${name}ThemeVariant"

    private val allTokens: List<PenpotToken> = tokens.sets.values.flatten()

    private val themes: List<PenpotTheme> =
        tokens.themes.ifEmpty {
            listOf(PenpotTheme(name = "Default", group = "", sets = tokens.sets.keys.toList()))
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
        val groupThemes: Set<String> = themes.map { it.group }.filter(String::isNotEmpty).toSet()
        if (groupThemes.size > 1) {
            fail(
                "The Penpot themes are in several groups (${groupThemes.joinToString()}), and " +
                    "only one group of themes is supported"
            )
        }

        val themeTokens: Map<PenpotTheme, List<ThemeToken>> = themes.associateWith(::themeTokens)
        val groups: Map<String, Map<String, Kind>> = checkGroups(themeTokens)
        if (groups.isEmpty()) fail("The Penpot file has no tokens that Compose can use")

        // Top-level values initialize in file order, so the token values go before the theme
        // instances that read them, and each token value after the ones it references.
        val instances: String = buildString { appendInstances(themeTokens, groups) }
        val body: String = buildString {
            appendThemeObject(groups)
            appendTheme(themeTokens, groups)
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

    private fun themeTokens(theme: PenpotTheme): List<ThemeToken> {
        val resolved: MutableMap<String, PenpotToken> = linkedMapOf()
        for (set in theme.sets) {
            for (token in tokens.sets[set].orEmpty()) resolved[token.name] = token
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
            ThemeToken(
                token = token,
                kind = kind,
                group = path.first(),
                property = path.drop(1).joinToString(".").toCamelName(),
            )
        }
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
        themeTokens: Map<PenpotTheme, List<ThemeToken>>
    ): Map<String, Map<String, Kind>> {
        val groups: MutableMap<String, MutableMap<String, Kind>> = sortedMapOf()
        themeTokens.forEach { (theme, list) ->
            list
                .groupBy { it.group to it.property }
                .filterValues { it.size > 1 }
                .forEach { (key, clashing) ->
                    fail(
                        "The Penpot tokens ${clashing.joinToString { "`${it.token.name}`" }} " +
                            "of the theme `${theme.name}` have the same Kotlin name " +
                            "`${key.first}.${key.second}`"
                    )
                }
            list.forEach { themeToken ->
                val properties = groups.getOrPut(themeToken.group) { sortedMapOf() }
                val previous: Kind? = properties.put(themeToken.property, themeToken.kind)
                if (previous != null && previous != themeToken.kind) {
                    fail(
                        "The Penpot token `${themeToken.token.name}` is a `${previous.kotlinType}`" +
                            " in a theme and a `${themeToken.kind.kotlinType}` in `${theme.name}`"
                    )
                }
            }
        }
        themeTokens.forEach { (theme, list) ->
            val present: Set<Pair<String, String>> = list.map { it.group to it.property }.toSet()
            val missing: List<String> = groups.flatMap { (group, properties) ->
                properties.keys.filter { (group to it) !in present }.map { "$group.$it" }
            }
            if (missing.isNotEmpty()) {
                fail(
                    "The Penpot theme `${theme.name}` has no tokens for " +
                        "${missing.joinToString()}, which other themes have"
                )
            }
        }
        return groups
    }

    // endregion

    // region emission

    private fun groupClass(group: String): String = "$name${group.toPascalName()}"

    private fun groupProperty(group: String): String = group.toCamelName()

    private fun local(group: String): String = "Local${groupClass(group)}"

    private fun themeEntry(theme: PenpotTheme): String = theme.name.toPascalName()

    private fun instanceName(theme: PenpotTheme, group: String): String =
        "${themeEntry(theme)}${groupClass(group)}"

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

    private fun isLightDark(): Boolean =
        themes.map { it.name.lowercase() }.toSet() == setOf("light", "dark")

    private fun StringBuilder.appendTheme(
        themeTokens: Map<PenpotTheme, List<ThemeToken>>,
        groups: Map<String, Map<String, Kind>>,
    ) {
        imports += listOf(Imports.Composable, Imports.CompositionLocalProvider)
        appendLine("/** The $name themes, as Penpot names them. */")
        appendLine("public enum class $variantEnum {")
        themes.forEach { appendLine("    ${themeEntry(it)},") }
        appendLine("}")
        appendLine()

        val defaultVariant: String =
            if (isLightDark()) {
                imports += Imports.IsSystemInDarkTheme
                val dark: String = themeEntry(themes.first { it.name.equals("dark", true) })
                val light: String = themeEntry(themes.first { it.name.equals("light", true) })
                "if (isSystemInDarkTheme()) $variantEnum.$dark else $variantEnum.$light"
            } else {
                "$variantEnum.${themeEntry(themes.first())}"
            }

        appendLine("/**")
        appendLine(
            " * Provides the $name tokens of [variant] to [content], read with `${name}Theme`."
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
        appendLine("    variant: $variantEnum = $defaultVariant,")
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
        groups.keys.forEach { group ->
            val dependsOnFonts: Boolean =
                themeTokens.values.any { list ->
                    list.any { it.group == group && dependsOnFonts(it.token) }
                }
            val local: String = groupProperty(group).removeSurrounding("`")
            if (dependsOnFonts) {
                imports += Imports.Remember
                appendLine(
                    "    val $local: ${groupClass(group)} = remember(variant, fontFamilies) {"
                )
                appendLine("        when (variant) {")
                themes.forEach { theme ->
                    val instance: String =
                        instanceName(theme, group).replaceFirstChar(Char::lowercaseChar)
                    appendLine(
                        "            $variantEnum.${themeEntry(theme)} -> $instance(fontFamilies)"
                    )
                }
                appendLine("        }")
                appendLine("    }")
            } else {
                appendLine("    val $local: ${groupClass(group)} = when (variant) {")
                themes.forEach { theme ->
                    appendLine(
                        "        $variantEnum.${themeEntry(theme)} -> ${instanceName(theme, group)}"
                    )
                }
                appendLine("    }")
            }
        }
        appendLine("    CompositionLocalProvider(")
        groups.keys.forEach { group ->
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

    private fun StringBuilder.appendInstances(
        themeTokens: Map<PenpotTheme, List<ThemeToken>>,
        groups: Map<String, Map<String, Kind>>,
    ) {
        themeTokens.forEach { (theme, list) ->
            groups.keys.forEach { group ->
                val groupTokens: List<ThemeToken> =
                    list.filter { it.group == group }.sortedBy { it.property }
                val dependsOnFonts: Boolean = groupTokens.any { dependsOnFonts(it.token) }
                val instance: String = instanceName(theme, group)
                val arguments: String =
                    groupTokens.joinToString(separator = "") {
                        "    ${it.property} = ${reference(it.token, it.kind)},\n"
                    }
                if (dependsOnFonts) {
                    val function: String = instance.replaceFirstChar(Char::lowercaseChar)
                    appendLine(
                        "private fun $function(fonts: $fontsClass): ${groupClass(group)} = " +
                            "${groupClass(group)}("
                    )
                } else {
                    appendLine(
                        "private val $instance: ${groupClass(group)} = ${groupClass(group)}("
                    )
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
        val themesWithSet: List<PenpotTheme> = themes.filter { from.set in it.sets }
        val orders: List<List<String>> =
            themesWithSet
                .map { theme ->
                    tokens.sets.keys.filter { it in theme.sourceSets || it in theme.sets }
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
        themeTokens: Map<PenpotTheme, List<ThemeToken>>,
    ) {
        imports += Imports.MaterialTheme
        val reference: List<ThemeToken> = themeTokens.getValue(themes.first())
        val colors: Map<String, Slot> =
            slots("color", Material3ColorSlots, material3.colors, reference) {
                it.kind == Kind.Color
            }
        val typography: Map<String, Slot> =
            slots("typography", Material3TypographySlots, material3.typography, reference) {
                it.kind == Kind.TextStyle
            }
        val shapes: Map<String, Slot> =
            slots("shape", Material3ShapeSlots, material3.shapes, reference) {
                it.kind == Kind.Dp && it.token.type == "borderRadius"
            }
        fun Slot.read(): String = "${group.toCamelName().removeSurrounding("`")}.$property"

        val arguments: MutableList<String> = mutableListOf()
        if (colors.isNotEmpty()) {
            imports += listOf(Imports.LightColorScheme, Imports.DarkColorScheme, Imports.Remember)
            val groups: String =
                colors.values
                    .map { it.group.toCamelName().removeSurrounding("`") }
                    .distinct()
                    .joinToString()
            appendLine("        val colorScheme = remember(variant, $groups) {")
            appendLine("            when (variant) {")
            themes.forEach { theme ->
                val scheme: String =
                    if (theme.name.contains("dark", ignoreCase = true)) "darkColorScheme"
                    else "lightColorScheme"
                appendLine("                $variantEnum.${themeEntry(theme)} ->")
                appendLine("                    $scheme(")
                colors.forEach { (slot, source) ->
                    appendLine("                        $slot = ${source.read()},")
                }
                appendLine("                    )")
            }
            appendLine("            }")
            appendLine("        }")
            arguments += "colorScheme = colorScheme"
        }
        if (typography.isNotEmpty()) {
            imports += listOf(Imports.Typography, Imports.Remember)
            val groups: String =
                typography.values
                    .map { it.group.toCamelName().removeSurrounding("`") }
                    .distinct()
                    .joinToString()
            appendLine("        val typography = remember($groups) {")
            appendLine("            Typography(")
            typography.forEach { (slot, source) ->
                appendLine("                $slot = ${source.read()},")
            }
            appendLine("            )")
            appendLine("        }")
            arguments += "typography = typography"
        }
        if (shapes.isNotEmpty()) {
            imports += listOf(Imports.Shapes, Imports.RoundedCornerShape, Imports.Remember)
            val groups: String =
                shapes.values
                    .map { it.group.toCamelName().removeSurrounding("`") }
                    .distinct()
                    .joinToString()
            appendLine("        val shapes = remember($groups) {")
            appendLine("            Shapes(")
            shapes.forEach { (slot, source) ->
                appendLine("                $slot = RoundedCornerShape(${source.read()}),")
            }
            appendLine("            )")
            appendLine("        }")
            arguments += "shapes = shapes"
        }
        appendLine("        MaterialTheme(${arguments.joinToString()}) { content() }")
    }

    /** Material slot → the token that fills it: the exceptions first, then by name. */
    private fun slots(
        category: String,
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
                val matches: List<ThemeToken> = candidates.filter {
                    it.token.name !in excepted &&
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
