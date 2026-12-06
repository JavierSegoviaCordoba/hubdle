package hubdle.platform

import java.io.File
import java.io.StringReader
import java.util.Properties
import org.gradle.api.GradleException
import org.gradle.api.Project

private const val GRADLE_PROPERTIES_FILE_NAME: String = "gradle.properties"
private const val LOCAL_PROPERTIES_FILE_NAME: String = "local.properties"
private const val DOT_ENV_FILE_NAME: String = ".env"
private const val GRADLE_PROJECT_ENVIRONMENT_VARIABLE_PREFIX: String = "ORG_GRADLE_PROJECT_"

public fun Project.findGradleProperty(name: String): String? =
    gradlePropertySources.firstNotNullOfOrNull { source: PropertySource ->
        source.find(name)
    }

internal fun Project.findEnvironmentVariable(name: String): String? =
    environmentVariableSources.firstNotNullOfOrNull { source: PropertySource ->
        source.find(name)
    }

public fun Project.findPropertyOrEnvironmentVariable(
    property: String,
    variable: String,
): String? {
    val lookups: List<Pair<PropertySource, String>> = buildList {
        add(commandLineSource to property)
        add(gradleProjectEnvironmentVariablesSource to property)
        add(environmentVariablesSource to variable)
        addAll(localPropertiesSources.map { source: PropertySource -> source to property })
        addAll(dotEnvSources.map { source: PropertySource -> source to variable })
        add(userGradlePropertiesSource to property)
        addAll(gradlePropertiesSources.map { source: PropertySource -> source to property })
    }
    return lookups.firstNotNullOfOrNull { (source: PropertySource, name: String) ->
        source.find(name)
    }
}

public fun Project.findBooleanPropertyOrEnvironmentVariable(
    property: String,
    variable: String,
): Boolean? = findPropertyOrEnvironmentVariable(property, variable)?.toBooleanValue(property)

internal fun String.toBooleanValue(name: String): Boolean =
    trim().lowercase().toBooleanStrictOrNull()
        ?: throw GradleException("'$name' must be 'true' or 'false', but it is '$this'")

private class PropertySource(
    private val description: String,
    private val value: (name: String) -> String?,
) {

    fun find(name: String): String? {
        val values: Map<String, String> =
            propertyNameVariants(name)
                .mapNotNull { variant: String ->
                    value(variant)?.let { found: String -> variant to found }
                }
                .toMap()
        val exactValue: String? = values[name]
        val distinctValues: Set<String> = values.values.toSet()
        return when {
            exactValue != null -> exactValue
            distinctValues.size > 1 ->
                throw GradleException(
                    "'$name' has conflicting values in $description: " +
                        values.entries.joinToString { (key: String, found: String) ->
                            "$key=$found"
                        }
                )
            else -> distinctValues.singleOrNull()
        }
    }
}

private val Project.gradlePropertySources: List<PropertySource>
    get() = buildList {
        add(commandLineSource)
        add(gradleProjectEnvironmentVariablesSource)
        addAll(localPropertiesSources)
        add(userGradlePropertiesSource)
        addAll(gradlePropertiesSources)
    }

private val Project.environmentVariableSources: List<PropertySource>
    get() = listOf(environmentVariablesSource) + dotEnvSources

private val Project.commandLineSource: PropertySource
    get() =
        PropertySource("the command line") { name: String ->
            gradle.startParameter.projectProperties[name]
        }

private val Project.gradleProjectEnvironmentVariablesSource: PropertySource
    get() =
        PropertySource("the environment variables") { name: String ->
            providers.environmentVariable("$GRADLE_PROJECT_ENVIRONMENT_VARIABLE_PREFIX$name").orNull
        }

private val Project.environmentVariablesSource: PropertySource
    get() =
        PropertySource("the environment variables") { name: String ->
            providers.environmentVariable(name).orNull
        }

private val Project.localPropertiesSources: List<PropertySource>
    get() = directories.map { directory: File ->
        propertiesSource(directory.resolve(LOCAL_PROPERTIES_FILE_NAME))
    }

private val Project.userGradlePropertiesSource: PropertySource
    get() = propertiesSource(gradle.gradleUserHomeDir.resolve(GRADLE_PROPERTIES_FILE_NAME))

private val Project.gradlePropertiesSources: List<PropertySource>
    get() = directories.map { directory: File ->
        propertiesSource(directory.resolve(GRADLE_PROPERTIES_FILE_NAME))
    }

private val Project.dotEnvSources: List<PropertySource>
    get() = directories.map { directory: File ->
        dotEnvSource(directory.resolve(DOT_ENV_FILE_NAME))
    }

private val Project.directories: List<File>
    get() =
        generateSequence(projectDir) { directory: File ->
                directory.parentFile.takeIf { directory != rootDir }
            }
            .toList()

private fun Project.propertiesSource(file: File): PropertySource {
    val properties: Map<String, String> by lazy {
        val text: String? = fileText(file)
        if (text == null) emptyMap()
        else {
            val loaded: Properties = Properties().apply { load(StringReader(text)) }
            loaded.stringPropertyNames().associateWith(loaded::getProperty)
        }
    }
    return PropertySource("'${file.path}'") { name: String -> properties[name] }
}

private fun Project.fileText(file: File): String? =
    providers.fileContents(objects.fileProperty().fileValue(file)).asText.orNull

private fun Project.dotEnvSource(file: File): PropertySource {
    val variables: Map<String, String> by lazy { fileText(file)?.parseDotEnv().orEmpty() }
    return PropertySource("'${file.path}'") { name: String -> variables[name] }
}

private fun String.parseDotEnv(): Map<String, String> =
    lineSequence()
        .map(String::trim)
        .filter { line: String -> line.isNotEmpty() && !line.startsWith("#") }
        .map { line: String -> line.removePrefix("export ").trim() }
        .mapNotNull { line: String ->
            val separatorIndex: Int = line.indexOf('=')
            if (separatorIndex <= 0) null
            else
                line.substring(0, separatorIndex).trim() to
                    line.substring(separatorIndex + 1).trim().unquoted()
        }
        .toMap()

private fun String.unquoted(): String {
    val isQuoted: Boolean = length >= 2 && first() == last() && (first() == '"' || first() == '\'')
    return if (isQuoted) substring(1, length - 1) else this
}
