package com.javiersc.sandbox

import org.gradle.api.Plugin
import org.gradle.api.Project

public class SandboxPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        target.tasks.register("sandbox") { task -> task.doLast { println("Sandbox") } }
    }
}
