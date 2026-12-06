package hubdle.platform

import java.io.File
import java.io.StringReader
import java.util.Properties
import org.gradle.api.GradleException
import org.gradle.api.Project

private const val GRADLE_PROPERTIES_FILE_NAME: String = "gradle.properties"
private const val LOCAL_PROPERTIES_FILE_NAME: String = "local.properties"
private const val GRADLE_PROJECT_ENVIRONMENT_VARIABLE_PREFIX: String = "ORG_GRADLE_PROJECT_"

public fun Project.findGradleProperty(name: String): String? =
    gradlePropertySources.firstNotNullOfOrNull { source: PropertySource ->
        source.find(name)
    }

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
