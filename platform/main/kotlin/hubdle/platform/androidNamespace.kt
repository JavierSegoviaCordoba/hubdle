package hubdle.platform

import org.gradle.api.Project
import org.gradle.api.provider.Provider

public fun Project.androidNamespace(): Provider<String> = provider {
    "${group.toString().sanitizeNamespace()}.${name.sanitizeNamespace()}"
        .split(".")
        .filter(String::isNotEmpty)
        .fold(emptyList<String>()) { segments: List<String>, segment: String ->
            if (segments.lastOrNull() == segment) segments else segments + segment
        }
        .joinToString(".")
}

private fun String.sanitizeNamespace(): String =
    replace(Regex("""\d+"""), "")
        .replace(Regex("""[-_/\\]+"""), ".")
        .replace(" ", "")
        .dropLastWhile { char: Char -> !char.isLetter() }
