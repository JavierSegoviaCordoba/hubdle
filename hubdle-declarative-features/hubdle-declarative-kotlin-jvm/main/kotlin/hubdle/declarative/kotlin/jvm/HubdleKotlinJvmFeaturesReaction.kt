package hubdle.declarative.kotlin.jvm

import hubdle.declarative.kotlin.jvm.dsl.HubdleKotlinJvmFeatures
import hubdle.platform.configureJvmToolchain
import hubdle.platform.dsl.HubdleJvmToolchain
import hubdle.platform.logLifecycle
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinJvmProjectExtension

internal class HubdleKotlinJvmFeaturesReaction : Reaction<HubdleKotlinJvmFeatures, Project> {

    override fun on(data: HubdleKotlinJvmFeatures, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val jvmToolchain: HubdleJvmToolchain? = data.jvmToolchain().orNull
            if (jvmToolchain != null && jvmToolchain.isEffectivelyEnabled(project)) {
                project.configureJvmToolchain(jvmToolchain)
            } else {
                project.configureJvmVersion(data)
            }
        }
    }

    private fun Project.configureJvmVersion(data: HubdleKotlinJvmFeatures) {
        val jvmVersion: JavaVersion = JavaVersion.toVersion(data.jvmVersion().get())
        logLifecycle(data, NAME) { "Project '$path' targets the JVM version '$jvmVersion'" }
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

    private fun Project.configureJvmToolchain(data: HubdleJvmToolchain) {
        logLifecycle(data, JVM_TOOLCHAIN) {
            "Project '$path' uses the JVM toolchain '${data.javaVersion().get()}'"
        }
        pluginManager.withPlugin(KOTLIN_JVM_PLUGIN_ID) { _: AppliedPlugin ->
            extensions.configure(KotlinJvmProjectExtension::class.java) {
                kotlin: KotlinJvmProjectExtension ->
                kotlin.configureJvmToolchain(data)
            }
        }
    }

    companion object {
        const val NAME: String = "features"
        const val PATH: String = "hubdle.kotlin.jvm.features"
        const val JVM_TOOLCHAIN: String = "jvmToolchain"
        const val JVM_TOOLCHAIN_PATH: String = "hubdle.kotlin.jvm.features.jvmToolchain"
        private const val KOTLIN_JVM_PLUGIN_ID: String = "org.jetbrains.kotlin.jvm"
    }
}
