package hubdle.declarative.kotlin.jvm

import hubdle.declarative.kotlin.jvm.dsl.HubdleKotlinJvmFeatures
import hubdle.platform.dsl.HubdleJvmToolchain
import hubdle.platform.logLifecycle
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope

internal class HubdleKotlinJvmFeaturesReaction : Reaction<HubdleKotlinJvmFeatures, Project> {

    override fun on(data: HubdleKotlinJvmFeatures, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val jvmToolchain: HubdleJvmToolchain? = data.jvmToolchain().orNull
            if (jvmToolchain != null && jvmToolchain.isEffectivelyEnabled(project)) {
                project.logLifecycle(jvmToolchain, JVM_TOOLCHAIN) {
                    "Project '${project.path}' uses the JVM toolchain " +
                        "'${jvmToolchain.javaVersion().get()}'"
                }
                project.configureKotlinJvmToolchain(jvmToolchain)
            } else {
                val jvmVersion: JavaVersion = JavaVersion.toVersion(data.jvmVersion().get())
                project.logLifecycle(data, NAME) {
                    "Project '${project.path}' targets the JVM version '$jvmVersion'"
                }
                project.configureKotlinJvmVersion(jvmVersion)
            }
        }
    }

    companion object {
        const val NAME: String = "features"
        const val PATH: String = "hubdle.kotlin.jvm.features"
        const val JVM_TOOLCHAIN: String = "jvmToolchain"
        const val JVM_TOOLCHAIN_PATH: String = "hubdle.kotlin.jvm.features.jvmToolchain"
    }
}
