package com.javiersc.hubdle.project.extensions._internal

import java.io.File
import org.gradle.api.Project
import org.gradle.api.provider.Provider

internal val Project.allKotlinSrcDirs: Provider<Set<File>>
    get() = provider {
        sourceSetsDirs(
            kotlin = { kotlinSourceSet -> kotlinSourceSet.kotlin.sourceDirectories },
            android = { androidSourceSet ->
                listOf(androidSourceSet.kotlin, androidSourceSet.java)
            },
        )
    }

internal val Project.allResourcesSrcDirs: Provider<Set<File>>
    get() = provider {
        sourceSetsDirs(
            kotlin = { kotlinSourceSet -> kotlinSourceSet.resources.sourceDirectories },
            android = { androidSourceSet -> listOf(androidSourceSet.resources) },
        )
    }

internal val Project.allKotlinSrcDirsWithoutBuild: Provider<Set<File>>
    get() = allKotlinSrcDirs.map { dirs ->
        val buildDir = layout.buildDirectory.asFile.get()
        dirs.filter { dir -> buildDir.absolutePath !in dir.absolutePath }.toSet()
    }

internal val Project.kotlinSrcDirs: Provider<Set<File>>
    get() = allKotlinSrcDirs.map { dirs ->
        dirs
            .filterNot { dir ->
                val relativePath: String = dir.relativeTo(projectDir).path
                val relativeDirs: List<String> = relativePath.split(File.separatorChar)
                relativeDirs.any(String::isTestDir)
            }
            .toSet()
    }

internal val Project.kotlinGeneratedSrcDirs: Provider<Set<File>>
    get() = kotlinSrcDirs.map { dirs ->
        val buildDir = layout.buildDirectory.asFile.get()
        dirs
            .filter { file -> buildDir.resolve("generated").absolutePath in file.absolutePath }
            .toSet()
    }

internal val Project.kotlinSrcDirsWithoutBuild: Provider<Set<File>>
    get() = kotlinSrcDirs.map { dirs ->
        dirs
            .filterNot { layout.buildDirectory.asFile.get().absolutePath in it.absolutePath }
            .toSet()
    }

internal val Project.kotlinTestsSrcDirs: Provider<Set<File>>
    get() = allKotlinSrcDirs.map { dirs ->
        dirs
            .filter { dir ->
                val relativePath: String = dir.relativeTo(projectDir).path
                val relativeDirs: List<String> = relativePath.split(File.separatorChar)
                relativeDirs.any(String::isTestDir)
            }
            .toSet()
    }

private val String.isTestDir: Boolean
    get() =
        when {
            this == "test" -> true
            this.contains("testFixtures", ignoreCase = true) -> false
            this.startsWith("test") -> true
            this.endsWith("Test") -> true
            else -> false
        }

internal val Project.kotlinGeneratedTestSrcDirs: Provider<Set<File>>
    get() = kotlinTestsSrcDirs.map { dirs ->
        val buildDir = layout.buildDirectory.asFile.get()
        dirs
            .filter { dir -> buildDir.resolve("generated").absolutePath in dir.absolutePath }
            .toSet()
    }

internal val Project.kotlinTestsSrcDirsWithoutBuild: Provider<Set<File>>
    get() = kotlinTestsSrcDirs.map { dirs ->
        val buildDir = layout.buildDirectory.asFile.get()
        dirs.filter { dir -> buildDir.absolutePath !in dir.absolutePath }.toSet()
    }
