package hubdle.declarative.kotlin.multiplatform

internal val HUBDLE_TARGETS: Set<String> =
    setOf(
        "android",
        "apple",
        "common",
        "ios",
        "js",
        "jvm",
        "jvmAndAndroid",
        "linux",
        "macos",
        "mingw",
        "native",
        "tvos",
        "wasm",
        "watchos",
    )

private val SOURCE_SET_DIRECTORIES: Map<String, String> = mapOf("androidHostTest" to "android/test")

internal fun sourceSetDirectory(name: String, targets: Set<String>): String {
    val directory: String? = SOURCE_SET_DIRECTORIES[name]
    if (directory != null) return directory
    val target: String =
        targets.filter { target: String -> name.startsWith(target) }.maxByOrNull(String::length)
            ?: return name
    return "$target/${name.removePrefix(target).decapitalize()}"
}

private fun String.decapitalize(): String = replaceFirstChar(Char::lowercaseChar)
