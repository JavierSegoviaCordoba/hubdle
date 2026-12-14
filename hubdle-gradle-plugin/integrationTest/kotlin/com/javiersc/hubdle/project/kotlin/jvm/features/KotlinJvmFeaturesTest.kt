package com.javiersc.hubdle.project.kotlin.jvm.features

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.dependencies._internal.aliases.javiersc_kotlin_test_junit5
import com.javiersc.hubdle.project.extensions.kotlin.features.shared.javierScKotlinTestJvmAlias
import com.javiersc.hubdle.project.extensions.kotlin.jvm.features.HubdleKotlinJvmFeaturesExtension
import com.javiersc.kotlin.kopy.args.KopyCopyFunctions
import com.javiersc.kotlin.kopy.args.KopyVisibility
import com.javiersc.kotlin.kopy.gradle.plugin.KopyExtension
import hubdle
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import kotlin.test.Test
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.testing.Test as TestTask
import org.gradle.api.tasks.testing.TestFrameworkOptions
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.jvm.toolchain.JavaToolchainSpec
import org.gradle.jvm.toolchain.JvmImplementation
import org.gradle.jvm.toolchain.JvmVendorSpec
import org.gradle.kotlin.dsl.the
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.powerassert.gradle.PowerAssertGradleExtension

internal class KotlinJvmFeaturesTest : GradleProjectTest() {

    @Test
    fun `molecule 1`() {
        kotlinJvmFeaturesTest(features = { features -> features.molecule() }) {
            pluginManager.hasPlugin(KOTLIN_COMPOSE_PLUGIN).shouldBeTrue()
            pluginManager.hasPlugin(COMPOSE_PLUGIN).shouldBeFalse()
        }
    }

    @Test
    fun `molecule with compose 1`() {
        kotlinJvmFeaturesTest(
            features = { features ->
                features.compose()
                features.molecule()
            }
        ) {
            pluginManager.hasPlugin(KOTLIN_COMPOSE_PLUGIN).shouldBeTrue()
            pluginManager.hasPlugin(COMPOSE_PLUGIN).shouldBeTrue()
        }
    }

    @Test
    fun `power assert 1`() {
        kotlinJvmFeaturesTest {
            pluginManager.hasPlugin("org.jetbrains.kotlin.plugin.power-assert").shouldBeTrue()

            val powerAssert: PowerAssertGradleExtension = the<PowerAssertGradleExtension>()
            powerAssert.functions.get().shouldContain("kotlin.test.assertTrue")
            powerAssert.includedSourceSets.get().shouldContain("test")
        }
    }

    @Test
    fun `power assert disabled 1`() {
        kotlinJvmFeaturesTest(
            features = { features -> features.powerAssert.isEnabled.set(false) }
        ) {
            pluginManager.hasPlugin("org.jetbrains.kotlin.plugin.power-assert").shouldBeFalse()
        }
    }

    @Test
    fun `kopy 1`() {
        kotlinJvmFeaturesTest(features = { features -> features.kopy() }) {
            pluginManager.hasPlugin("com.javiersc.kotlin.kopy").shouldBeTrue()
            pluginManager.hasPlugin("org.jetbrains.kotlin.plugin.atomicfu").shouldBeTrue()

            val kopy: KopyExtension = the<KopyExtension>()
            kopy.copyFunctions
                .get()
                .shouldBe(listOf(KopyCopyFunctions.Copy, KopyCopyFunctions.Invoke))
            kopy.visibility.get().shouldBe(KopyVisibility.Auto)
        }
    }

    @Test
    fun `kopy with functions and visibility 1`() {
        kotlinJvmFeaturesTest(
            features = { features ->
                features.kopy { kopy ->
                    kopy.functions(KopyCopyFunctions.Copy)
                    kopy.visibility(KopyVisibility.Public)
                }
            }
        ) {
            val kopy: KopyExtension = the<KopyExtension>()
            kopy.copyFunctions.get().shouldBe(listOf(KopyCopyFunctions.Copy))
            kopy.visibility.get().shouldBe(KopyVisibility.Public)
        }
    }

    @Test
    fun `extended stdlib 1`() {
        kotlinJvmFeaturesTest {
            val options: TestFrameworkOptions = tasks.withType<TestTask>().first().options
            javierScKotlinTestJvmAlias(options).shouldBe(javiersc_kotlin_test_junit5)
        }
    }

    @Test
    fun `jvm toolchain 1`() {
        kotlinJvmFeaturesTest(
            features = { features ->
                features.jvmToolchain { toolchain -> toolchain.javaVersion(JavaVersion.VERSION_17) }
            }
        ) {
            val toolchain: JavaToolchainSpec = the<JavaPluginExtension>().toolchain
            toolchain.languageVersion.get().shouldBe(JavaLanguageVersion.of(17))
            toolchain.vendor.isPresent.shouldBeTrue()
            toolchain.implementation.get().shouldBe(JvmImplementation.VENDOR_SPECIFIC)
        }
    }

    @Test
    fun `jvm toolchain with vendor and implementation 1`() {
        kotlinJvmFeaturesTest(
            features = { features ->
                features.jvmToolchain { toolchain ->
                    toolchain.javaVersion(JavaVersion.VERSION_17)
                    toolchain.vendor(JvmVendorSpec.AZUL)
                    toolchain.implementation(JvmImplementation.J9)
                }
            }
        ) {
            val toolchain: JavaToolchainSpec = the<JavaPluginExtension>().toolchain
            toolchain.vendor.get().shouldBe(JvmVendorSpec.AZUL)
            toolchain.implementation.get().shouldBe(JvmImplementation.J9)
        }
    }

    private fun kotlinJvmFeaturesTest(
        features: (HubdleKotlinJvmFeaturesExtension) -> Unit = {},
        test: Project.() -> Unit,
    ) {
        gradleProjectTest(name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.format { format -> format.isEnabled.set(false) }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin -> kotlin.jvm { jvm -> jvm.features(features) } }
            }

            project.evaluate()

            test()
        }
    }

    private companion object {
        const val COMPOSE_PLUGIN: String = "org.jetbrains.compose"
        const val KOTLIN_COMPOSE_PLUGIN: String = "org.jetbrains.kotlin.plugin.compose"
    }
}
