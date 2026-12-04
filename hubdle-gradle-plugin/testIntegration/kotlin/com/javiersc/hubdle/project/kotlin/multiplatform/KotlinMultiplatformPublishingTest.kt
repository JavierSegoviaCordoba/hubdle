package com.javiersc.hubdle.project.kotlin.multiplatform

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.gradle.project.test.extensions.evaluate
import hubdle
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldContainOnly
import java.io.File
import kotlin.test.Test
import org.gradle.api.NamedDomainObjectCollection
import org.gradle.api.Project
import org.gradle.api.publish.PublishingExtension
import org.gradle.api.publish.maven.MavenPublication
import org.gradle.kotlin.dsl.the
import org.gradle.kotlin.dsl.withType

internal class KotlinMultiplatformPublishingTest : GradleProjectTest() {

    @Test
    fun `publish normal 1`() {
        gradleProjectTest(name = "sandbox-project", gradleUserHomeDir = gradleUserHomeDir) {
            version = "9.8.3-alpha.4"

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.publishing()
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin ->
                    kotlin.multiplatform { multiplatform ->
                        multiplatform.android { android -> android.compileSdk.set(35) }
                        multiplatform.jvm()
                    }
                }
            }

            evaluate()

            val publications: NamedDomainObjectCollection<MavenPublication> = mavenPublications

            val artifactIds: List<String> = publications.map { publication ->
                "${publication.name}=${publication.artifactId}"
            }
            artifactIds.shouldContainExactlyInAnyOrder(
                "kotlinMultiplatform=sandbox-project",
                "android=sandbox-project-android",
                "jvm=sandbox-project-jvm",
            )

            val versions: List<String> = publications.map(MavenPublication::getVersion)
            versions.shouldContainOnly("9.8.3-alpha.4")
        }
    }

    @Test
    fun `publish normal 2`() {
        gradleProjectTest(name = "sandbox-project", gradleUserHomeDir = gradleUserHomeDir) {
            version = "7.3.4-beta.2"

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.publishing()
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin ->
                    kotlin.multiplatform { multiplatform ->
                        multiplatform.android { android -> android.compileSdk.set(35) }
                        multiplatform.androidNative { androidNative ->
                            androidNative.androidNativeArm32()
                            androidNative.androidNativeArm64()
                            androidNative.androidNativeX64()
                            androidNative.androidNativeX86()
                        }
                        multiplatform.apple { apple ->
                            apple.ios { ios ->
                                ios.iosArm64()
                                ios.iosX64()
                                ios.iosSimulatorArm64()
                            }
                            apple.macos { macos -> macos.macosArm64() }
                            apple.tvos { tvos ->
                                tvos.tvosArm64()
                                tvos.tvosSimulatorArm64()
                            }
                            apple.watchos { watchos ->
                                watchos.watchosArm64()
                                watchos.watchosDeviceArm64()
                                watchos.watchosSimulatorArm64()
                            }
                        }
                        multiplatform.jvm()
                        multiplatform.js { js ->
                            js.browser()
                            js.nodejs()
                        }
                        multiplatform.linux { linux ->
                            linux.linuxArm64()
                            linux.linuxX64()
                        }
                        multiplatform.mingw { mingw -> mingw.mingwX64() }
                        multiplatform.wasm { wasm ->
                            wasm.js { js ->
                                js.browser()
                                js.d8()
                                js.nodejs()
                            }
                            wasm.wasi { wasi -> wasi.nodejs() }
                        }
                    }
                }
            }

            evaluate()

            val publications: NamedDomainObjectCollection<MavenPublication> = mavenPublications

            val artifactIds: List<String> = publications.map { publication ->
                "${publication.name}=${publication.artifactId}"
            }
            artifactIds.shouldContainExactlyInAnyOrder(
                "kotlinMultiplatform=sandbox-project",
                "android=sandbox-project-android",
                "androidNativeArm32=sandbox-project-androidnativearm32",
                "androidNativeArm64=sandbox-project-androidnativearm64",
                "androidNativeX64=sandbox-project-androidnativex64",
                "androidNativeX86=sandbox-project-androidnativex86",
                "iosArm64=sandbox-project-iosarm64",
                "iosSimulatorArm64=sandbox-project-iossimulatorarm64",
                "iosX64=sandbox-project-iosx64",
                "js=sandbox-project-js",
                "jvm=sandbox-project-jvm",
                "linuxArm64=sandbox-project-linuxarm64",
                "linuxX64=sandbox-project-linuxx64",
                "macosArm64=sandbox-project-macosarm64",
                "mingwX64=sandbox-project-mingwx64",
                "tvosArm64=sandbox-project-tvosarm64",
                "tvosSimulatorArm64=sandbox-project-tvossimulatorarm64",
                "wasmJs=sandbox-project-wasm-js",
                "wasmWasi=sandbox-project-wasm-wasi",
                "watchosArm64=sandbox-project-watchosarm64",
                "watchosDeviceArm64=sandbox-project-watchosdevicearm64",
                "watchosSimulatorArm64=sandbox-project-watchossimulatorarm64",
            )

            val versions: List<String> = publications.map(MavenPublication::getVersion)
            versions.shouldContainOnly("7.3.4-beta.2")
        }
    }

    @Test
    fun `publish snapshot 1`() {
        gradleProjectTest(name = "sandbox-project", gradleUserHomeDir = gradleUserHomeDir) {
            version = "3.6.7-SNAPSHOT"

            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.publishing()
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.kotlin { kotlin ->
                    kotlin.multiplatform { multiplatform ->
                        multiplatform.android { android -> android.compileSdk.set(35) }
                        multiplatform.jvm()
                    }
                }
            }

            evaluate()

            val publications: NamedDomainObjectCollection<MavenPublication> = mavenPublications

            val artifactIds: List<String> = publications.map { publication ->
                "${publication.name}=${publication.artifactId}"
            }
            artifactIds.shouldContainExactlyInAnyOrder(
                "kotlinMultiplatform=sandbox-project",
                "android=sandbox-project-android",
                "jvm=sandbox-project-jvm",
            )

            val versions: List<String> = publications.map(MavenPublication::getVersion)
            versions.shouldContainOnly("3.6.7-SNAPSHOT")
        }
    }

    private val gradleUserHomeDir: File = File("build/project-builder/gradle-user-home")

    private val Project.mavenPublications: NamedDomainObjectCollection<MavenPublication>
        get() = the<PublishingExtension>().publications.withType<MavenPublication>()
}
