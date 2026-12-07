package hubdle.platform

import org.gradle.api.Project
import org.gradle.api.plugins.JavaApplication
import org.gradle.api.provider.Provider

private const val APPLICATION_PLUGIN_ID: String = "application"

public fun Project.configureJavaApplication(mainClass: Provider<String>) {
    pluginManager.apply(APPLICATION_PLUGIN_ID)
    extensions.configure(JavaApplication::class.java) { application: JavaApplication ->
        application.mainClass.set(mainClass)
    }
}
