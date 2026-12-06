package hubdle.declarative.java

import hubdle.declarative.java.dsl.HubdleJavaFeatures
import hubdle.platform.configureJvmToolchain
import hubdle.platform.dsl.HubdleJvmToolchain
import hubdle.platform.logLifecycle
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleJavaFeaturesReaction : Reaction<HubdleJavaFeatures, Project> {

    override fun on(data: HubdleJavaFeatures, project: Project, scope: ReactionScope) {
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

    private fun Project.configureJvmVersion(data: HubdleJavaFeatures) {
        val jvmVersion: JavaVersion = JavaVersion.toVersion(data.jvmVersion().get())
        logLifecycle(data, NAME) { "Project '$path' targets the JVM version '$jvmVersion'" }
        pluginManager.withPlugin(JAVA_PLUGIN_ID) { _: AppliedPlugin ->
            extensions.configure(JavaPluginExtension::class.java) { java: JavaPluginExtension ->
                java.sourceCompatibility = jvmVersion
                java.targetCompatibility = jvmVersion
            }
        }
    }

    private fun Project.configureJvmToolchain(data: HubdleJvmToolchain) {
        logLifecycle(data, JVM_TOOLCHAIN) {
            "Project '$path' uses the JVM toolchain '${data.javaVersion().get()}'"
        }
        pluginManager.withPlugin(JAVA_PLUGIN_ID) { _: AppliedPlugin ->
            extensions.configure(JavaPluginExtension::class.java) { java: JavaPluginExtension ->
                java.configureJvmToolchain(data)
            }
        }
    }

    companion object {
        const val NAME: String = "features"
        const val PATH: String = "hubdle.java.features"
        const val JVM_TOOLCHAIN: String = "jvmToolchain"
        const val JVM_TOOLCHAIN_PATH: String = "hubdle.java.features.jvmToolchain"
        private const val JAVA_PLUGIN_ID: String = "java"
    }
}
