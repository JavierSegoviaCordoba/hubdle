package hubdle.platform

private val PROPERTY_NAME_SEPARATORS: Regex = Regex("[._]")
private val CAMEL_CASE_BOUNDARY: Regex = Regex("(?<=[a-z0-9])(?=[A-Z])")

internal fun propertyNameVariants(name: String): Set<String> {
    val segments: List<String> = name.split(".").filter(String::isNotEmpty)
    val words: List<String> = segments.flatMap { segment: String -> segment.split("_") }
    val lowercaseWords: List<String> =
        words.filter(String::isNotEmpty).map(String::lowercaseIfUppercase)
    val uppercaseSegments: List<String> = segments.map { segment: String ->
        segment.split(PROPERTY_NAME_SEPARATORS).flatMap(String::splitCamelCase).joinToString("_")
    }
    val uppercaseWords: List<String> = uppercaseSegments.flatMap { segment: String ->
        segment.split("_")
    }
    return linkedSetOf(
        name,
        lowercaseWords.joinToString("."),
        lowercaseWords.joinToString("_"),
        uppercaseSegments.joinToString("."),
        uppercaseWords.joinToString("."),
        uppercaseWords.joinToString("_"),
    )
}

private fun String.lowercaseIfUppercase(): String = if (this == uppercase()) lowercase() else this

private fun String.splitCamelCase(): List<String> =
    split(CAMEL_CASE_BOUNDARY).filter(String::isNotEmpty).map(String::uppercase)
