package com.example.roborazzi

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.runDesktopComposeUiTest
import io.github.takahirom.roborazzi.captureRoboImage
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class GreetingScreenshotTest {

    @Test
    fun greeting() = runDesktopComposeUiTest {
        setContent { Greeting(name = "Roborazzi") }
        onRoot().captureRoboImage(filePath = "greeting/light.png")
    }
}
