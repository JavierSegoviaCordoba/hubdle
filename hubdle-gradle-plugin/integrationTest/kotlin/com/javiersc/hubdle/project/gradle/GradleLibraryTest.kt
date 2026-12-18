package com.javiersc.hubdle.project.gradle

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.hubdle.project.extensions.gradle.HubdleGradleExtension
import hubdle
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import kotlin.test.Test
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.Dependency
import org.gradle.api.artifacts.FileCollectionDependency
import org.gradle.api.tasks.testing.Test as TestTask
import org.gradle.kotlin.dsl.gradleKotlinDsl
import org.gradle.kotlin.dsl.named

/** A Gradle library: what a plugin gets from `java-gradle-plugin`, without being a plugin. */
internal class GradleLibraryTest : GradleProjectTest() {

    @Test
    fun `gradle library 1`() {
        gradleLibraryTest(gradle = { gradle -> gradle.library() }) {
            pluginManager.hasPlugin("org.gradle.java-gradle-plugin").shouldBeFalse()
            pluginManager.hasPlugin("com.gradle.plugin-publish").shouldBeFalse()

            // `AllFeaturesTest` covers the Hubdle catalog dependencies (`gradle-extensions`...), as
            // a
            // `ProjectBuilder` project has no version catalogs.
            dependencies("implementation").shouldContainAll(GRADLE_API, GRADLE_KOTLIN_DSL)
            for (configuration in TEST_CONFIGURATIONS) {
                dependencies(configuration).shouldContain(GRADLE_TEST_KIT)
            }

            for (task in TEST_TASKS) {
                jvmArguments(task).shouldContainAll(currentJavaArguments)
                jvmArguments(task).count(OPEN_JAVA_LANG::equals).shouldBe(1)
            }
        }
    }

    @Test
    fun `gradle library without extended gradle 1`() {
        gradleLibraryTest(
            gradle = { gradle -> gradle.library { library -> library.extendedGradle(false) } }
        ) {
            dependencies("implementation").shouldContain(GRADLE_API)
            dependencies("implementation").shouldNotContain(GRADLE_KOTLIN_DSL)
            dependencies("testImplementation").shouldContain(GRADLE_TEST_KIT)

            jvmArguments("test").shouldContainAll(currentJavaArguments)
        }
    }

    @Test
    fun `gradle library and plugin 1`() {
        gradleLibraryTest(
            gradle = { gradle ->
                gradle.library()
                gradle.plugin()
            }
        ) {
            pluginManager.hasPlugin("org.gradle.java-gradle-plugin").shouldBeTrue()

            // `java-gradle-plugin` adds the arguments, `library()` doesn't add them again
            for (task in TEST_TASKS) {
                jvmArguments(task).shouldContainAll(currentJavaArguments)
                jvmArguments(task).count(OPEN_JAVA_LANG::equals).shouldBe(1)
            }
        }
    }

    private fun gradleLibraryTest(
        gradle: (HubdleGradleExtension) -> Unit,
        test: Project.() -> Unit,
    ) {
        gradleProjectTest(name = "sandbox") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.format { format -> format.isEnabled.set(false) }
                    config.publishing { publishing ->
                        publishing.gradlePortal { gradlePortal ->
                            gradlePortal.isEnabled.set(false)
                        }
                        publishing.mavenCentral { mavenCentral ->
                            mavenCentral.isEnabled.set(false)
                        }
                    }
                    config.versioning { versioning -> versioning.isEnabled.set(false) }
                }
                hubdle.gradle(gradle)
                hubdle.kotlin { kotlin ->
                    kotlin.jvm { jvm ->
                        jvm.integrationTest()
                        jvm.functionalTest()
                    }
                }
            }

            project.evaluate()

            test()
        }
    }

    /** The dependencies of [configuration], as `group:name`, `gradleApi`, `gradleKotlinDsl`... */
    private fun Project.dependencies(configuration: String): List<String> {
        val gradleDependencies: Map<String, String> =
            mapOf(
                dependencies.gradleApi().filesName to GRADLE_API,
                gradleKotlinDsl().filesName to GRADLE_KOTLIN_DSL,
                dependencies.gradleTestKit().filesName to GRADLE_TEST_KIT,
            )
        return configurations.getByName(configuration).dependencies.map { dependency ->
            when (dependency) {
                is FileCollectionDependency -> {
                    val name: String = dependency.filesName
                    gradleDependencies.getOrDefault(name, name)
                }
                else -> "${dependency.group}:${dependency.name}"
            }
        }
    }

    /** Each Gradle dependency is a new instance, but its files keep the same name. */
    private val Dependency.filesName: String
        get() = if (this is FileCollectionDependency) files.toString() else toString()

    private fun Project.jvmArguments(task: String): List<String> =
        tasks.named<TestTask>(task).get().jvmArgumentProviders.flatMap { provider ->
            provider.asArguments()
        }

    /** The tests run in the current JVM, Gradle adds more arguments since Java 24. */
    private val currentJavaArguments: List<String>
        get() =
            if (JavaVersion.current() >= JavaVersion.VERSION_24) {
                listOf(OPEN_JAVA_LANG, ALLOW_UNSAFE_MEMORY_ACCESS)
            } else {
                listOf(OPEN_JAVA_LANG)
            }
}

private const val GRADLE_API: String = "gradleApi"
private const val GRADLE_KOTLIN_DSL: String = "gradleKotlinDsl"
private const val GRADLE_TEST_KIT: String = "gradleTestKit"

private const val OPEN_JAVA_LANG: String = "--add-opens=java.base/java.lang=ALL-UNNAMED"
private const val ALLOW_UNSAFE_MEMORY_ACCESS: String = "--sun-misc-unsafe-memory-access=allow"

private val TEST_CONFIGURATIONS: List<String> =
    listOf(
        "testImplementation",
        "integrationTestImplementation",
        "functionalTestImplementation",
    )

private val TEST_TASKS: List<String> = listOf("test", "integrationTest", "functionalTest")
