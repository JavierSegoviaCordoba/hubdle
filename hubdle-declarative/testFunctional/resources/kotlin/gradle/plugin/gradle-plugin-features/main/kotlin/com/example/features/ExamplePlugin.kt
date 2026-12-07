package com.example.features

import org.gradle.api.Plugin
import org.gradle.api.Project

public class ExamplePlugin : Plugin<Project> {

    override fun apply(target: Project) {
        target.tasks.register("greet") { task -> task.doLast { println("Hello") } }
    }
}
