package com.javiersc.hubdle.project.extensions._internal

import org.gradle.api.NamedDomainObjectSet
import org.gradle.api.Project
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal val Project.kotlinSourceSetMainOrCommonMainOrNull: NamedDomainObjectSet<KotlinSourceSet>?
    get() = kotlinSourceSetsOrNull?.named { name -> name == "main" || name == "commonMain" }
