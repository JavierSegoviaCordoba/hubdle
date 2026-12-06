package hubdle.declarative.kotlin.jvm

import hubdle.declarative.kotlin.jvm.dsl.HubdleJvmToolchain
import hubdle.declarative.kotlin.jvm.dsl.HubdleKotlinJvmFeatures
import hubdle.declarative.kotlin.jvm.dsl.JvmImplementation
import hubdle.declarative.kotlin.jvm.dsl.JvmVendor
import hubdle.declarative.kotlin.jvm.dsl.KnownJvmVendor
import hubdle.platform.logLifecycle
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.xdl.Reaction
import org.gradle.api.xdl.ReactionScope
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.jvm.toolchain.JavaToolchainSpec
import org.gradle.jvm.toolchain.JvmImplementation as GradleJvmImplementation
import org.gradle.jvm.toolchain.JvmVendorSpec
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
        val javaVersion: Int = data.javaVersion().get()
        val vendor: JvmVendor? = data.vendor().orNull
        val implementation: JvmImplementation? = data.implementation().orNull
        logLifecycle(data, JVM_TOOLCHAIN) {
            "Project '$path' uses the JVM toolchain '$javaVersion'"
        }
        pluginManager.withPlugin(KOTLIN_JVM_PLUGIN_ID) { _: AppliedPlugin ->
            extensions.configure(KotlinJvmProjectExtension::class.java) {
                kotlin: KotlinJvmProjectExtension ->
                kotlin.jvmToolchain { spec: JavaToolchainSpec ->
                    spec.languageVersion.set(JavaLanguageVersion.of(javaVersion))
                    if (vendor != null) spec.vendor.set(vendor.toJvmVendorSpec())
                    if (implementation != null) {
                        spec.implementation.set(implementation.toGradleJvmImplementation())
                    }
                }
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

private fun JvmVendor.toJvmVendorSpec(): JvmVendorSpec =
    when (this) {
        is JvmVendor.StringValue -> JvmVendorSpec.matching(value())
        is KnownJvmVendor -> toJvmVendorSpec()
    }

private fun KnownJvmVendor.toJvmVendorSpec(): JvmVendorSpec =
    when (this) {
        KnownJvmVendor.adoptium -> JvmVendorSpec.ADOPTIUM
        KnownJvmVendor.amazon -> JvmVendorSpec.AMAZON
        KnownJvmVendor.apple -> JvmVendorSpec.APPLE
        KnownJvmVendor.azul -> JvmVendorSpec.AZUL
        KnownJvmVendor.bellsoft -> JvmVendorSpec.BELLSOFT
        KnownJvmVendor.graalVm -> JvmVendorSpec.GRAAL_VM
        KnownJvmVendor.hewlettPackard -> JvmVendorSpec.HEWLETT_PACKARD
        KnownJvmVendor.ibm -> JvmVendorSpec.IBM
        KnownJvmVendor.jetbrains -> JvmVendorSpec.JETBRAINS
        KnownJvmVendor.microsoft -> JvmVendorSpec.MICROSOFT
        KnownJvmVendor.oracle -> JvmVendorSpec.ORACLE
        KnownJvmVendor.sap -> JvmVendorSpec.SAP
        KnownJvmVendor.tencent -> JvmVendorSpec.TENCENT
    }

private fun JvmImplementation.toGradleJvmImplementation(): GradleJvmImplementation =
    when (this) {
        JvmImplementation.vendorSpecific -> GradleJvmImplementation.VENDOR_SPECIFIC
        JvmImplementation.j9 -> GradleJvmImplementation.J9
    }
