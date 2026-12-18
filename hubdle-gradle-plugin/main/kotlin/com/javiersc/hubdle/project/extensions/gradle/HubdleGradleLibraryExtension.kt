package com.javiersc.hubdle.project.extensions.gradle

import com.javiersc.hubdle.project.extensions.HubdleDslMarker
import com.javiersc.hubdle.project.extensions._internal.FUNCTIONAL_TEST
import com.javiersc.hubdle.project.extensions._internal.INTEGRATION_TEST
import com.javiersc.hubdle.project.extensions._internal.MAIN
import com.javiersc.hubdle.project.extensions._internal.TEST
import com.javiersc.hubdle.project.extensions._internal.TEST_FIXTURES
import com.javiersc.hubdle.project.extensions._internal.library
import com.javiersc.hubdle.project.extensions.apis.HubdleConfigurableExtension
import com.javiersc.hubdle.project.extensions.apis.HubdleEnableableExtension
import com.javiersc.hubdle.project.extensions.dependencies._internal.aliases.javiersc_gradle_extensions
import com.javiersc.hubdle.project.extensions.dependencies._internal.aliases.javiersc_gradle_test_extensions
import com.javiersc.hubdle.project.extensions.gradle._internal.GradleTestJvmArguments
import com.javiersc.hubdle.project.extensions.java.hubdleJava
import com.javiersc.hubdle.project.extensions.kotlin._internal.forKotlinSetsDependencies
import com.javiersc.hubdle.project.extensions.kotlin.jvm.hubdleKotlinJvm
import com.javiersc.hubdle.project.extensions.shared.HubdleGradleDependencies
import javax.inject.Inject
import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.testing.Test
import org.gradle.kotlin.dsl.withType

/**
 * A Gradle library: code that Gradle plugins use, which isn't a plugin itself, so it isn't
 * published to the Gradle Plugin Portal.
 *
 * Its tests get the JVM arguments that `java-gradle-plugin` gives the tests of a plugin, which
 * `ProjectBuilder` needs on Java 9 and later.
 */
public open class HubdleGradleLibraryExtension @Inject constructor(project: Project) :
    HubdleConfigurableExtension(project), HubdleGradleDependencies {

    override val isEnabled: Property<Boolean> = property { false }

    override val oneOfExtensions: Set<HubdleEnableableExtension>
        get() = setOf(hubdleJava, hubdleKotlinJvm)

    /** A plugin already gets all of this from `java-gradle-plugin`. */
    override val noneOfExtensions: Set<HubdleEnableableExtension>
        get() = setOf(hubdleGradlePlugin)

    public val extendedGradle: Property<Boolean> = property { true }

    @HubdleDslMarker
    public fun extendedGradle(extendedGradle: Boolean) {
        this.extendedGradle.set(extendedGradle)
    }

    override fun Project.defaultConfiguration() {
        lazyConfigurable {
            forKotlinSetsDependencies(MAIN) { implementation(gradleApi()) }
            forKotlinSetsDependencies(TEST, FUNCTIONAL_TEST, INTEGRATION_TEST, TEST_FIXTURES) {
                implementation(gradleTestKit())
            }

            if (extendedGradle.get()) {
                forKotlinSetsDependencies(MAIN) {
                    implementation(gradleKotlinDsl())
                    implementation(library(javiersc_gradle_extensions))
                }
                forKotlinSetsDependencies(
                    TEST,
                    FUNCTIONAL_TEST,
                    INTEGRATION_TEST,
                    TEST_FIXTURES,
                ) {
                    implementation(library(javiersc_gradle_test_extensions))
                }
            }
        }

        lazyConfigurable {
            tasks.withType<Test>().configureEach { test ->
                val javaMajorVersion: Provider<Int> =
                    test.javaLauncher.map { launcher ->
                        launcher.metadata.languageVersion.asInt()
                    }
                test.jvmArgumentProviders.add(GradleTestJvmArguments(javaMajorVersion))
            }
        }
    }
}
