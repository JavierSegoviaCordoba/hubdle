package hubdle.platform

import hubdle.platform.dsl.HubdleJvmToolchain
import hubdle.platform.dsl.JvmImplementation
import hubdle.platform.dsl.JvmVendor
import hubdle.platform.dsl.KnownJvmVendor
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.jvm.toolchain.JavaToolchainSpec
import org.gradle.jvm.toolchain.JvmImplementation as GradleJvmImplementation
import org.gradle.jvm.toolchain.JvmVendorSpec
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension

public fun KotlinProjectExtension.configureJvmToolchain(toolchain: HubdleJvmToolchain) {
    jvmToolchain { spec: JavaToolchainSpec -> spec.configure(toolchain) }
}

public fun JavaPluginExtension.configureJvmToolchain(toolchain: HubdleJvmToolchain) {
    toolchain { spec: JavaToolchainSpec -> spec.configure(toolchain) }
}

private fun JavaToolchainSpec.configure(toolchain: HubdleJvmToolchain) {
    val javaVersion: Int = toolchain.javaVersion().get()
    val vendor: JvmVendor? = toolchain.vendor().orNull
    val implementation: JvmImplementation? = toolchain.implementation().orNull
    languageVersion.set(JavaLanguageVersion.of(javaVersion))
    if (vendor != null) this.vendor.set(vendor.toJvmVendorSpec())
    if (implementation != null) {
        this.implementation.set(implementation.toGradleJvmImplementation())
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
