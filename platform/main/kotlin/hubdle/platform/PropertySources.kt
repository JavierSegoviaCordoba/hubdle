package hubdle.platform

import java.io.File
import java.io.StringReader
import java.util.Properties
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.initialization.Settings
import org.gradle.api.invocation.Gradle
import org.gradle.api.provider.ProviderFactory

private const val GRADLE_PROPERTIES_FILE_NAME: String = "gradle.properties"
private const val LOCAL_PROPERTIES_FILE_NAME: String = "local.properties"
private const val DOT_ENV_FILE_NAME: String = ".env"
private const val GRADLE_PROJECT_ENVIRONMENT_VARIABLE_PREFIX: String = "ORG_GRADLE_PROJECT_"

public fun Project.findGradleProperty(name: String): String? =
    propertyContext.findGradleProperty(name)

public fun Settings.findGradleProperty(name: String): String? =
    propertyContext.findGradleProperty(name)

internal fun Project.findEnvironmentVariable(name: String): String? =
    propertyContext.findEnvironmentVariable(name)

internal fun Settings.findEnvironmentVariable(name: String): String? =
    propertyContext.findEnvironmentVariable(name)

public fun Project.findPropertyOrEnvironmentVariable(
    property: String,
    variable: String,
): String? = propertyContext.findPropertyOrEnvironmentVariable(property, variable)

public fun Settings.findPropertyOrEnvironmentVariable(
    property: String,
    variable: String,
): String? = propertyContext.findPropertyOrEnvironmentVariable(property, variable)

public fun Project.findBooleanPropertyOrEnvironmentVariable(
    property: String,
    variable: String,
): Boolean? = findPropertyOrEnvironmentVariable(property, variable)?.toBooleanValue(property)

internal fun String.toBooleanValue(name: String): Boolean =
    trim().lowercase().toBooleanStrictOrNull()
        ?: throw GradleException("'$name' must be 'true' or 'false', but it is '$this'")

private class PropertyContext(
    val gradle: Gradle,
    val providers: ProviderFactory,
    val directories: List<File>,
    val fileText: (file: File) -> String?,
)

private val Project.propertyContext: PropertyContext
    get() =
        PropertyContext(
            gradle = gradle,
            providers = providers,
            directories =
                generateSequence(projectDir) { directory: File ->
                        directory.parentFile.takeIf { directory != rootDir }
                    }
                    .toList(),
            fileText = { file: File ->
                providers.fileContents(objects.fileProperty().fileValue(file)).asText.orNull
            },
        )

private val Settings.propertyContext: PropertyContext
    get() =
        PropertyContext(
            gradle = gradle,
            providers = providers,
            directories = listOf(settingsDir),
            fileText = { file: File ->
                providers
                    .fileContents(layout.settingsDirectory.file(file.absolutePath))
                    .asText
                    .orNull
            },
        )

private fun PropertyContext.findGradleProperty(name: String): String? =
    gradlePropertySources.firstNotNullOfOrNull { source: PropertySource ->
        source.find(name)
    }

private fun PropertyContext.findEnvironmentVariable(name: String): String? =
    environmentVariableSources.firstNotNullOfOrNull { source: PropertySource ->
        source.find(name)
    }

private fun PropertyContext.findPropertyOrEnvironmentVariable(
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

private val PropertyContext.gradlePropertySources: List<PropertySource>
    get() = buildList {
        add(commandLineSource)
        add(gradleProjectEnvironmentVariablesSource)
        addAll(localPropertiesSources)
        add(userGradlePropertiesSource)
        addAll(gradlePropertiesSources)
    }

private val PropertyContext.environmentVariableSources: List<PropertySource>
    get() = listOf(environmentVariablesSource) + dotEnvSources

private val PropertyContext.commandLineSource: PropertySource
    get() =
        PropertySource("the command line") { name: String ->
            gradle.startParameter.projectProperties[name]
        }

private val PropertyContext.gradleProjectEnvironmentVariablesSource: PropertySource
    get() =
        PropertySource("the environment variables") { name: String ->
            providers.environmentVariable("$GRADLE_PROJECT_ENVIRONMENT_VARIABLE_PREFIX$name").orNull
        }

private val PropertyContext.environmentVariablesSource: PropertySource
    get() =
        PropertySource("the environment variables") { name: String ->
            providers.environmentVariable(name).orNull
        }

private val PropertyContext.localPropertiesSources: List<PropertySource>
    get() = directories.map { directory: File ->
        propertiesSource(directory.resolve(LOCAL_PROPERTIES_FILE_NAME))
    }

private val PropertyContext.userGradlePropertiesSource: PropertySource
    get() = propertiesSource(gradle.gradleUserHomeDir.resolve(GRADLE_PROPERTIES_FILE_NAME))

private val PropertyContext.gradlePropertiesSources: List<PropertySource>
    get() = directories.map { directory: File ->
        propertiesSource(directory.resolve(GRADLE_PROPERTIES_FILE_NAME))
    }

private val PropertyContext.dotEnvSources: List<PropertySource>
    get() = directories.map { directory: File ->
        dotEnvSource(directory.resolve(DOT_ENV_FILE_NAME))
    }

private fun PropertyContext.propertiesSource(file: File): PropertySource {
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

private fun PropertyContext.dotEnvSource(file: File): PropertySource {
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
