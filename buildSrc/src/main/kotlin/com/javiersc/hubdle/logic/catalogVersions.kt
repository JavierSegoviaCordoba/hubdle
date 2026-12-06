package com.javiersc.hubdle.logic

import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.tasks.TaskProvider

private const val HUBDLE_CATALOG: String = "hubdle"

fun Project.catalogVersions(
    packageName: String,
    vararg aliases: String,
): TaskProvider<GenerateCatalogVersionsTask> {
    val catalog: VersionCatalog =
        extensions.getByType(VersionCatalogsExtension::class.java).named(HUBDLE_CATALOG)
    val versions: Map<String, String> =
        aliases.associate { alias: String ->
            val version: String =
                checkNotNull(catalog.findVersion(alias).orElse(null)) {
                        "The '$alias' version is not in the '$HUBDLE_CATALOG' catalog"
                    }
                    .requiredVersion
            alias.toConstantName() to version
        }
    val generateCatalogVersions: TaskProvider<GenerateCatalogVersionsTask> =
        GenerateCatalogVersionsTask.register(this)
    generateCatalogVersions.configure {
        this.packageName.set(packageName)
        this.versions.set(versions)
    }
    return generateCatalogVersions
}

private fun String.toConstantName(): String = uppercase().replace(Regex("[-._]"), "_")
