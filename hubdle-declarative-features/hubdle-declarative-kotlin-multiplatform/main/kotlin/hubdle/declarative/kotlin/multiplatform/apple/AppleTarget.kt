package hubdle.declarative.kotlin.multiplatform.apple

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

internal class AppleTarget(
    val name: String,
    val create: (KotlinMultiplatformExtension) -> Unit,
)

internal val IOS_ARM64: AppleTarget =
    AppleTarget("iosArm64") { kotlin: KotlinMultiplatformExtension -> kotlin.iosArm64() }

internal val IOS_SIMULATOR_ARM64: AppleTarget =
    AppleTarget("iosSimulatorArm64") { kotlin: KotlinMultiplatformExtension ->
        kotlin.iosSimulatorArm64()
    }

internal val IOS_X64: AppleTarget =
    AppleTarget("iosX64") { kotlin: KotlinMultiplatformExtension -> kotlin.iosX64() }

internal val MACOS_ARM64: AppleTarget =
    AppleTarget("macosArm64") { kotlin: KotlinMultiplatformExtension -> kotlin.macosArm64() }

internal val TVOS_ARM64: AppleTarget =
    AppleTarget("tvosArm64") { kotlin: KotlinMultiplatformExtension -> kotlin.tvosArm64() }

internal val TVOS_SIMULATOR_ARM64: AppleTarget =
    AppleTarget("tvosSimulatorArm64") { kotlin: KotlinMultiplatformExtension ->
        kotlin.tvosSimulatorArm64()
    }

internal val WATCHOS_ARM64: AppleTarget =
    AppleTarget("watchosArm64") { kotlin: KotlinMultiplatformExtension -> kotlin.watchosArm64() }

internal val WATCHOS_DEVICE_ARM64: AppleTarget =
    AppleTarget("watchosDeviceArm64") { kotlin: KotlinMultiplatformExtension ->
        kotlin.watchosDeviceArm64()
    }

internal val WATCHOS_SIMULATOR_ARM64: AppleTarget =
    AppleTarget("watchosSimulatorArm64") { kotlin: KotlinMultiplatformExtension ->
        kotlin.watchosSimulatorArm64()
    }

internal val APPLE_TARGETS: List<AppleTarget> =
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

internal class AppleGroup(
    val feature: HubdleFeature,
    val name: String,
    val path: String,
    val allEnabled: Boolean,
    val main: Provider<HubdleKotlinMultiplatformSourceSet>,
    val test: Provider<HubdleKotlinMultiplatformSourceSet>,
    val targets: Map<AppleTarget, Provider<HubdleKotlinMultiplatformTarget>>,
)

internal fun Project.configureAppleGroup(group: AppleGroup) {
    logLifecycle(group.feature, group.name) {
        "Feature '${group.name}' enabled on '$path'"
    }
    withKotlinMultiplatform { kotlin: KotlinMultiplatformExtension ->
        kotlin.configureSourceSetDependencies(group.name, group.main, group.test)
        for ((target: AppleTarget, data: Provider<HubdleKotlinMultiplatformTarget>) in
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
