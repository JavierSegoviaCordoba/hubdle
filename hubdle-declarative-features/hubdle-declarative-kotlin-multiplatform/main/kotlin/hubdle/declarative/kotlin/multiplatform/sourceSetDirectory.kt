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

private const val ANDROID: String = "android"

private const val ANDROID_NATIVE: String = "androidNative"

internal fun sourceSetDirectory(name: String, targets: Set<String>): String {
    val target: String =
        targets.filter { target: String -> name.startsWith(target) }.maxByOrNull(String::length)
            ?: return name
    return when {
        target == ANDROID && name.startsWith(ANDROID_NATIVE) ->
            "$ANDROID_NATIVE/${name.removePrefix(ANDROID_NATIVE).decapitalize()}"
        else -> "$target/${name.removePrefix(target).decapitalize()}"
    }
}

private fun String.decapitalize(): String = replaceFirstChar(Char::lowercaseChar)
