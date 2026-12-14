@file:Suppress("PackageDirectoryMismatch")

package com.kotlin.jvm.sandbox.project.plugin

import org.gradle.api.Plugin
import org.gradle.api.Project

class ExamplePlugin : Plugin<Project> {

    override fun apply(target: Project) {}
}
