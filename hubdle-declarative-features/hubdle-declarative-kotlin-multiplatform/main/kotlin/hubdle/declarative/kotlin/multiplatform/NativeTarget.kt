package hubdle.declarative.kotlin.multiplatform

import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformSourceSet
import hubdle.declarative.kotlin.multiplatform.dsl.HubdleKotlinMultiplatformTarget
import hubdle.platform.configureDependencies
import hubdle.platform.dsl.HubdleFeature
import hubdle.platform.isFeatureEnabled
import hubdle.platform.logLifecycle
import org.gradle.api.Project
import org.gradle.api.plugins.AppliedPlugin
import org.gradle.api.provider.Provider
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSet

internal class NativeTarget(
    val name: String,
    val create: (KotlinMultiplatformExtension) -> Unit,
)

internal val IOS_ARM64: NativeTarget =
    NativeTarget("iosArm64") { kotlin: KotlinMultiplatformExtension -> kotlin.iosArm64() }

internal val IOS_SIMULATOR_ARM64: NativeTarget =
    NativeTarget("iosSimulatorArm64") { kotlin: KotlinMultiplatformExtension ->
        kotlin.iosSimulatorArm64()
    }

internal val IOS_X64: NativeTarget =
    NativeTarget("iosX64") { kotlin: KotlinMultiplatformExtension -> kotlin.iosX64() }

internal val MACOS_ARM64: NativeTarget =
    NativeTarget("macosArm64") { kotlin: KotlinMultiplatformExtension -> kotlin.macosArm64() }

internal val TVOS_ARM64: NativeTarget =
    NativeTarget("tvosArm64") { kotlin: KotlinMultiplatformExtension -> kotlin.tvosArm64() }

internal val TVOS_SIMULATOR_ARM64: NativeTarget =
    NativeTarget("tvosSimulatorArm64") { kotlin: KotlinMultiplatformExtension ->
        kotlin.tvosSimulatorArm64()
    }

internal val WATCHOS_ARM64: NativeTarget =
    NativeTarget("watchosArm64") { kotlin: KotlinMultiplatformExtension -> kotlin.watchosArm64() }

internal val WATCHOS_DEVICE_ARM64: NativeTarget =
    NativeTarget("watchosDeviceArm64") { kotlin: KotlinMultiplatformExtension ->
        kotlin.watchosDeviceArm64()
    }

internal val WATCHOS_SIMULATOR_ARM64: NativeTarget =
    NativeTarget("watchosSimulatorArm64") { kotlin: KotlinMultiplatformExtension ->
        kotlin.watchosSimulatorArm64()
    }

internal val LINUX_ARM64: NativeTarget =
    NativeTarget("linuxArm64") { kotlin: KotlinMultiplatformExtension -> kotlin.linuxArm64() }

internal val LINUX_X64: NativeTarget =
    NativeTarget("linuxX64") { kotlin: KotlinMultiplatformExtension -> kotlin.linuxX64() }

internal val MINGW_X64: NativeTarget =
    NativeTarget("mingwX64") { kotlin: KotlinMultiplatformExtension -> kotlin.mingwX64() }

internal val APPLE_TARGETS: List<NativeTarget> =
    listOf(
        IOS_ARM64,
        IOS_SIMULATOR_ARM64,
        IOS_X64,
        MACOS_ARM64,
        TVOS_ARM64,
        TVOS_SIMULATOR_ARM64,
        WATCHOS_ARM64,
        WATCHOS_DEVICE_ARM64,
        WATCHOS_SIMULATOR_ARM64,
    )

internal val LINUX_TARGETS: List<NativeTarget> = listOf(LINUX_ARM64, LINUX_X64)

internal val MINGW_TARGETS: List<NativeTarget> = listOf(MINGW_X64)

internal val NATIVE_TARGETS: List<NativeTarget> = APPLE_TARGETS + LINUX_TARGETS + MINGW_TARGETS

internal class NativeGroup(
    val feature: HubdleFeature,
    val name: String,
    val path: String,
    val allEnabled: Boolean,
    val main: Provider<HubdleKotlinMultiplatformSourceSet>,
    val test: Provider<HubdleKotlinMultiplatformSourceSet>,
    val targets: Map<NativeTarget, Provider<HubdleKotlinMultiplatformTarget>>,
)

internal fun Project.configureNativeGroup(group: NativeGroup) {
    logLifecycle(group.feature, group.name) {
        "Feature '${group.name}' enabled on '$path'"
    }
    withKotlinMultiplatform { kotlin: KotlinMultiplatformExtension ->
        kotlin.configureSourceSetDependencies(group.name, group.main, group.test)
        for ((target: NativeTarget, data: Provider<HubdleKotlinMultiplatformTarget>) in
            group.targets) {
            val targetData: HubdleKotlinMultiplatformTarget? = data.orNull
            val targetPath: String = "${group.path}.${target.name}"
            val isTargetEnabled: Boolean =
                when {
                    targetData != null ->
                        isFeatureEnabled(
                            feature = targetData,
                            path = targetPath,
                            parentEnabled = true,
                        )
                    else -> group.allEnabled
                }
            if (isTargetEnabled) {
                target.create(kotlin)
                if (targetData != null) {
                    kotlin.configureSourceSetDependencies(
                        name = target.name,
                        main = targetData.main(),
                        test = targetData.test(),
                    )
                }
            }
        }
    }
}

internal fun Project.withKotlinMultiplatform(action: (KotlinMultiplatformExtension) -> Unit) {
    pluginManager.withPlugin(KOTLIN_MULTIPLATFORM_PLUGIN_ID) { _: AppliedPlugin ->
        action(extensions.getByType(KotlinMultiplatformExtension::class.java))
    }
}

internal fun KotlinMultiplatformExtension.configureSourceSetDependencies(
    name: String,
    main: Provider<HubdleKotlinMultiplatformSourceSet>,
    test: Provider<HubdleKotlinMultiplatformSourceSet>,
) {
    sourceSets
        .matching { sourceSet: KotlinSourceSet -> sourceSet.name == "${name}Main" }
        .configureEach { sourceSet: KotlinSourceSet -> sourceSet.configureDependencies(main) }
    sourceSets
        .matching { sourceSet: KotlinSourceSet -> sourceSet.name == "${name}Test" }
        .configureEach { sourceSet: KotlinSourceSet -> sourceSet.configureDependencies(test) }
}

private const val KOTLIN_MULTIPLATFORM_PLUGIN_ID: String = "org.jetbrains.kotlin.multiplatform"
