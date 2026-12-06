package hubdle.declarative.kotlin.android

import com.android.build.api.dsl.CommonExtension
import hubdle.declarative.kotlin.android.dsl.HubdleKotlinAndroidFeatures
import hubdle.platform.configureJvmToolchain
import hubdle.platform.dsl.HubdleJvmToolchain
import hubdle.platform.logLifecycle
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension

internal class HubdleKotlinAndroidFeaturesReaction :
    Reaction<HubdleKotlinAndroidFeatures, Project> {

    override fun on(data: HubdleKotlinAndroidFeatures, project: Project, scope: ReactionScope) {
        if (data.isEffectivelyEnabled(project, scope)) {
            project.logLifecycle(data, NAME) { "Feature '$NAME' enabled on '${project.path}'" }
            val jvmToolchain: HubdleJvmToolchain? = data.jvmToolchain().orNull
            project.withAndroid { android: CommonExtension ->
                if (jvmToolchain != null && jvmToolchain.isEffectivelyEnabled(project)) {
                    project.configureJvmToolchain(jvmToolchain)
                } else {
                    project.configureJvmVersion(data, android)
                }
            }
        }
    }

    private fun Project.configureJvmVersion(
        data: HubdleKotlinAndroidFeatures,
        android: CommonExtension,
    ) {
        val jvmVersion: JavaVersion = JavaVersion.toVersion(data.jvmVersion().get())
        logLifecycle(data, NAME) { "Project '$path' targets the JVM version '$jvmVersion'" }
        android.compileOptions.sourceCompatibility = jvmVersion
        android.compileOptions.targetCompatibility = jvmVersion
    }

    private fun Project.configureJvmToolchain(data: HubdleJvmToolchain) {
        logLifecycle(data, JVM_TOOLCHAIN) {
            "Project '$path' uses the JVM toolchain '${data.javaVersion().get()}'"
        }
        extensions.getByType(KotlinProjectExtension::class.java).configureJvmToolchain(data)
    }

    companion object {
        const val NAME: String = "features"
        const val PATH: String = "hubdle.kotlin.android.features"
        const val JVM_TOOLCHAIN: String = "jvmToolchain"
        const val JVM_TOOLCHAIN_PATH: String = "hubdle.kotlin.android.features.jvmToolchain"
    }
}
