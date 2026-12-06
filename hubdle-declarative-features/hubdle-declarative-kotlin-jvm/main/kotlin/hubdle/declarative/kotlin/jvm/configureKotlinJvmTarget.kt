package hubdle.declarative.kotlin.jvm

import hubdle.platform.configureJvmToolchain
import hubdle.platform.dsl.HubdleJvmToolchain
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.plugins.JavaPluginExtension
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

public fun Project.configureKotlinJvmVersion(jvmVersion: JavaVersion) {
    pluginManager.withPlugin(KOTLIN_JVM_PLUGIN_ID) { _: AppliedPlugin ->
        extensions.configure(JavaPluginExtension::class.java) { java: JavaPluginExtension ->
            java.sourceCompatibility = jvmVersion
            java.targetCompatibility = jvmVersion
        }
        extensions.configure(KotlinJvmProjectExtension::class.java) {
            kotlin: KotlinJvmProjectExtension ->
            kotlin.compilerOptions.jvmTarget.set(JvmTarget.fromTarget("$jvmVersion"))
        }
    }
}

public fun Project.configureKotlinJvmToolchain(toolchain: HubdleJvmToolchain) {
    pluginManager.withPlugin(KOTLIN_JVM_PLUGIN_ID) { _: AppliedPlugin ->
        extensions.configure(KotlinJvmProjectExtension::class.java) {
            kotlin: KotlinJvmProjectExtension ->
            kotlin.configureJvmToolchain(toolchain)
        }
    }
}
