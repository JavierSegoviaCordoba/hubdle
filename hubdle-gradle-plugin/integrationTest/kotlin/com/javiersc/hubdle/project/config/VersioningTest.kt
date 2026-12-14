package com.javiersc.hubdle.project.config

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import com.javiersc.semver.project.gradle.plugin.CalverExtension
import com.javiersc.semver.project.gradle.plugin.SemverExtension
import hubdle
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import kotlin.test.Test
import org.gradle.kotlin.dsl.the
import org.gradle.kotlin.dsl.withType
import org.jetbrains.changelog.ChangelogPluginExtension
import org.jetbrains.changelog.tasks.BaseChangelogTask

internal class VersioningTest : GradleProjectTest() {

    @Test
    fun `given semver by default when the project is evaluated then semver is applied`() {
        gradleProjectTest(name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.documentation { documentation -> documentation.changelog() }
                    config.versioning { versioning ->
                        versioning.semver { semver -> semver.tagPrefix.set("v") }
                    }
                }
            }

            project.evaluate()

            pluginManager.hasPlugin("com.javiersc.semver").shouldBeTrue()
            pluginManager.hasPlugin("com.javiersc.calver").shouldBeFalse()
            the<SemverExtension>().tagPrefix.get().shouldBe("v")
            the<ChangelogPluginExtension>().versionPrefix.get().shouldBe("v")
            tasks.names.shouldContain("createSemverTag")
            tasks.names.shouldNotContain("createCalverTag")
        }
    }

    @Test
    fun `given calver when the project is evaluated then calver is applied instead of semver`() {
        gradleProjectTest(name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")
            hubdle { hubdle ->
                hubdle.config { config ->
                    config.documentation { documentation -> documentation.changelog() }
                    config.versioning { versioning ->
                        versioning.calver { calver -> calver.tagPrefix.set("a") }
                    }
                }
            }

            project.evaluate()

            pluginManager.hasPlugin("com.javiersc.calver").shouldBeTrue()
            pluginManager.hasPlugin("com.javiersc.semver").shouldBeFalse()
            the<CalverExtension>().tagPrefix.get().shouldBe("a")
            the<ChangelogPluginExtension>().versionPrefix.get().shouldBe("a")
            tasks.names.shouldContain("createCalverTag")
            tasks.names.shouldNotContain("createSemverTag")

            // Without `-Pcalver.tagPrefix=a` this is not the project to release
            val changelogTasks = tasks.withType<BaseChangelogTask>().toList()
            changelogTasks.shouldNotBeEmpty()
            changelogTasks.none { task -> task.enabled }.shouldBeTrue()
        }
    }
}
