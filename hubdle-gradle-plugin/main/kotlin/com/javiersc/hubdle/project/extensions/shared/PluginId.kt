package com.javiersc.hubdle.project.extensions.shared

public enum class PluginId(public val id: String) {
    AdarshrTestLogger("com.adarshr.test-logger"),
    AndroidApplication("com.android.application"),
    AndroidLibrary("com.android.library"),
    AndroidKotlinMultiplatformLibrary("com.android.kotlin.multiplatform.library"),
    AutonomousappsTestkit("com.autonomousapps.testkit"),
    CodingfelineBuildkonfig("com.codingfeline.buildkonfig"),
    Detekt("dev.detekt"),
    DiffplugSpotless("com.diffplug.spotless"),
    GradleApplication("org.gradle.application"),
    GradleJava("org.gradle.java"),
    GradlePluginCompatibility("org.gradle.plugin-compatibility"),
    GradlePluginPublish("com.gradle.plugin-publish"),
    GradleSigning("org.gradle.signing"),
    GradleVersionCatalog("version-catalog"),
    Java("java"),
    JavaGradlePlugin("java-gradle-plugin"),
    JavaTestFixtures("java-test-fixtures"),
    JavierscHubdle("com.javiersc.hubdle"),
    JavierscCalverGradlePlugin("com.javiersc.calver"),
    JavierscKotlinKopyGradlePlugin("com.javiersc.kotlin.kopy"),
    JavierscSemverGradlePlugin("com.javiersc.semver"),
    JetbrainsChangelog("org.jetbrains.changelog"),
    JetbrainsCompose("org.jetbrains.compose"),
    JetbrainsDokka("org.jetbrains.dokka"),
    JetbrainsIntellij("org.jetbrains.intellij.platform"),
    JetbrainsKotlinAndroid("org.jetbrains.kotlin.android"),
    JetbrainsKotlinCompilerPluginDevKit("org.jetbrains.kotlin.compiler.plugin.devkit"),
    JetbrainsKotlinCompilerPluginDevKitCompilerLibrary(
        "org.jetbrains.kotlin.compiler.plugin.devkit.compiler-library"
    ),
    JetbrainsKotlinCompilerPluginDevKitCompilerPlugin(
        "org.jetbrains.kotlin.compiler.plugin.devkit.compiler-plugin"
    ),
    JetbrainsKotlinCompilerPluginDevKitGradlePlugin(
        "org.jetbrains.kotlin.compiler.plugin.devkit.gradle-plugin"
    ),
    JetbrainsKotlinJvm("org.jetbrains.kotlin.jvm"),
    JetbrainsKotlinMultiplatform("org.jetbrains.kotlin.multiplatform"),
    JetbrainsKotlinPluginCompose("org.jetbrains.kotlin.plugin.compose"),
    JetbrainsKotlinAtomicfu("org.jetbrains.kotlin.plugin.atomicfu"),
    JetbrainsKotlinPluginPowerAssert("org.jetbrains.kotlin.plugin.power-assert"),
    JetbrainsKotlinPluginSerialization("org.jetbrains.kotlin.plugin.serialization"),
    JetbrainsKotlinxKoverAggregation("org.jetbrains.kotlinx.kover.aggregation"),
    MavenPublish("org.gradle.maven-publish"),
    Sonarqube("org.sonarqube"),
    SqlDelight("app.cash.sqldelight"),
    TakahiromRoborazzi("io.github.takahirom.roborazzi"),
    VanniktechMavenPublish("com.vanniktech.maven.publish"),
    VyarusMkdocsBuild("ru.vyarus.mkdocs-build");

    override fun toString(): String = id
}
