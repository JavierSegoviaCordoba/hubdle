@file:Suppress("PackageDirectoryMismatch")

package com.kotlin.jvm.sandbox.project.gradle.library

import org.gradle.api.Project

fun Project.isExample(): Boolean = name == "example"
