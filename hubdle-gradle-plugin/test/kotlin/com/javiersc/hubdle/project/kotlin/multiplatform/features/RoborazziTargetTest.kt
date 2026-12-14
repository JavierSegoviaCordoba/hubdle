package com.javiersc.hubdle.project.kotlin.multiplatform.features

import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.RoborazziTarget
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.roborazziVariantName
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.testDependencies
import com.javiersc.hubdle.project.extensions.kotlin.multiplatform.features.testSourceSetName
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import kotlin.test.Test

internal class RoborazziTargetTest {

    @Test
    fun `jvm screenshot tests use roborazzi compose desktop in jvmTest`() {
        RoborazziTarget.Jvm.testSourceSetName.shouldBe("jvmTest")
        RoborazziTarget.Jvm.testDependencies.shouldContainExactly(
            "jetbrains.compose.ui.test",
            "takahirom.roborazzi.compose.desktop",
        )
    }

    @Test
    fun `android screenshot tests use roborazzi compose and robolectric in androidHostTest`() {
        RoborazziTarget.Android.testSourceSetName.shouldBe("androidHostTest")
        RoborazziTarget.Android.testDependencies.shouldContainExactly(
            "takahirom.roborazzi.compose",
            "robolectric.robolectric",
            "androidx.compose.ui.test.junit4",
            "androidx.compose.ui.test.manifest",
        )
    }

    @Test
    fun `ios screenshot tests use roborazzi compose ios in iosTest`() {
        RoborazziTarget.Ios.testSourceSetName.shouldBe("iosTest")
        RoborazziTarget.Ios.testDependencies.shouldContainExactly(
            "jetbrains.compose.ui.test",
            "takahirom.roborazzi.compose.ios",
        )
    }

    @Test
    fun `the roborazzi variant of a test run`() {
        roborazziVariantName(targetName = "jvm", testRunName = "test").shouldBe("jvm")
        roborazziVariantName(targetName = "iosSimulatorArm64", testRunName = "test")
            .shouldBe("iosSimulatorArm64")
        roborazziVariantName(targetName = "desktop", testRunName = "custom")
            .shouldBe("desktopCustom")
    }
}
