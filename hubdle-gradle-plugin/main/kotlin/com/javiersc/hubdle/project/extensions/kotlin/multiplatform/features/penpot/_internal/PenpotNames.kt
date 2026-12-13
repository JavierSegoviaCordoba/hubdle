package com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpot._internal

/** The words of a Penpot name: `on-primary` is `on`, `primary`, and `type.body-sm` is `type`... */
private fun String.words(): List<String> = split(Regex("[^A-Za-z0-9]+")).filter(String::isNotEmpty)

/**
 * Joins words keeping numbers apart (`1-5` is `1_5`, not `15`), and starts with `_` when the first
 * word is a number, since a Kotlin name can't start with a digit (`space.2xl` is `_2xl`).
 */
private fun List<String>.join(first: (String) -> String): String = buildString {
    this@join.forEachIndexed { index, word ->
        val previous: Char? = lastOrNull()
        if (index == 0 && word.first().isDigit()) append("_")
        if (previous != null && previous.isDigit() && word.first().isDigit()) append("_")
        append(if (index == 0) first(word) else word.capitalized())
    }
}

private fun String.capitalized(): String = replaceFirstChar(Char::uppercaseChar)

private fun String.decapitalized(): String = replaceFirstChar(Char::lowercaseChar)

/** `on-primary` → `onPrimary`, `map.slate-700` → `mapSlate700`. */
internal fun String.toCamelName(): String = words().join { it.decapitalized() }.escapedKeyword()

/** `color/light` → `ColorLight`, `color.on-primary` → `ColorOnPrimary`. */
internal fun String.toPascalName(): String = words().join { it.capitalized() }

private val HardKeywords: Set<String> =
    setOf(
        "as",
        "break",
        "class",
        "continue",
        "do",
        "else",
        "false",
        "for",
        "fun",
        "if",
        "in",
        "interface",
        "is",
        "null",
        "object",
        "package",
        "return",
        "super",
        "this",
        "throw",
        "true",
        "try",
        "typealias",
        "typeof",
        "val",
        "var",
        "when",
        "while",
    )

private fun String.escapedKeyword(): String = if (this in HardKeywords) "`$this`" else this

/**
 * Expands the size abbreviations of a camel name to Material's words, so `displayLg` matches
 * `displayLarge` and `sm` matches `small`.
 */
internal fun String.expandSizes(): String {
    val parts: List<String> = split(Regex("(?=[A-Z])"))
    return parts
        .mapIndexed { index, part ->
            val expanded: String =
                when (part.lowercase()) {
                    "xs" -> "extraSmall"
                    "sm" -> "small"
                    "md" -> "medium"
                    "lg" -> "large"
                    "xl" -> "extraLarge"
                    else -> part
                }
            if (index == 0) expanded.decapitalized() else expanded.capitalized()
        }
        .joinToString("")
}
