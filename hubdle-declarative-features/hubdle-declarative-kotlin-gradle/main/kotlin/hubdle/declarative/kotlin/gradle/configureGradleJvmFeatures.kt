package hubdle.declarative.kotlin.gradle

import hubdle.declarative.kotlin.jvm.configureKotlinJvmToolchain
import hubdle.declarative.kotlin.jvm.configureKotlinJvmVersion
import hubdle.platform.dsl.HubdleFeature
import hubdle.platform.dsl.HubdleJvmToolchain
import hubdle.platform.isFeatureEnabled
import hubdle.platform.logLifecycle
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.provider.Provider

internal fun Project.configureGradleJvmFeatures(
    feature: HubdleFeature,
    path: String,
    jvmVersion: Provider<Int>,
    jvmToolchain: Provider<HubdleJvmToolchain>,
) {
    val toolchain: HubdleJvmToolchain? =
        jvmToolchain.orNull?.takeIf { toolchain: HubdleJvmToolchain ->
            isFeatureEnabled(
                feature = toolchain,
                path = "$path.$JVM_TOOLCHAIN",
                parentEnabled = true,
            )
        }
    if (toolchain != null) {
        logLifecycle(toolchain, JVM_TOOLCHAIN) {
            "Project '${this.path}' uses the JVM toolchain '${toolchain.javaVersion().get()}'"
        }
        configureKotlinJvmToolchain(toolchain)
    } else {
        val version: JavaVersion = JavaVersion.toVersion(jvmVersion.get())
        logLifecycle(feature, FEATURES) {
            "Project '${this.path}' targets the JVM version '$version'"
        }
        configureKotlinJvmVersion(version)
    }
}

internal const val FEATURES: String = "features"

private const val JVM_TOOLCHAIN: String = "jvmToolchain"
