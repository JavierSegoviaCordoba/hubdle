package com.javiersc.hubdle.project.kotlin.multiplatform.features.penpot

import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.penpotComposeLibraries
import io.kotest.matchers.shouldBe
import kotlin.test.Test

internal class PenpotComposeLibrariesTest {

    @Test
    fun `compose libraries of the theme 1`() {
        penpotComposeLibraries(material3 = false)
            .shouldBe(
                listOf(
                    "jetbrains.compose.runtime",
                    "jetbrains.compose.foundation",
                    "jetbrains.compose.ui",
                )
            )
    }

    @Test
    fun `material 3 only with material3 1`() {
        penpotComposeLibraries(material3 = true)
            .shouldBe(
                listOf(
                    "jetbrains.compose.runtime",
                    "jetbrains.compose.foundation",
                    "jetbrains.compose.ui",
                    "jetbrains.compose.material3",
                )
            )
    }
}
