package com.javiersc.hubdle.project

import com.javiersc.gradle.project.test.extensions.GradleProjectTest
import hubdle
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.string.shouldContain
import kotlin.test.Test

internal class CheckCompatibilityTest : GradleProjectTest() {

    @Test
    fun `check compatibility 1`() {
        gradleProjectTest(name = "sandbox-project") {
            pluginManager.apply("com.javiersc.hubdle")

            val exception: IllegalStateException =
                shouldThrow<IllegalStateException> {
                    hubdle { hubdle ->
                        hubdle.config { config ->
                            config.versioning { versioning -> versioning.isEnabled.set(false) }
                        }
                        hubdle.kotlin { kotlin ->
                            kotlin.android { android -> android.library() }
                            kotlin.jvm()
                        }
                    }
                }

            exception.message.shouldContain(
                """
                |There is more than one `kotlin` project enabled:
                |  - Android(isEnabled = true)
                |    - Application(isEnabled = false)
                |    - Library(isEnabled = true)
                |  - Jvm(isEnabled = true)
                |  - Multiplatform(isEnabled = false)
                """
                    .trimMargin()
            )
        }
    }
}
