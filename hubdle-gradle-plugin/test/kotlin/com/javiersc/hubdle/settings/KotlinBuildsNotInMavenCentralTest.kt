package com.javiersc.hubdle.settings

import io.kotest.matchers.shouldBe
import kotlin.test.Test

internal class KotlinBuildsNotInMavenCentralTest {

    private val regex: Regex = Regex(KotlinBuildsNotInMavenCentralVersionRegex)

    @Test
    fun `the IntelliJ IDEA and dev Kotlin builds are not looked up in Maven Central`() {
        regex.matches("2.5.0-ij263-56").shouldBe(true)
        regex.matches("2.4.20-ij261-118").shouldBe(true)
        regex.matches("2.5.0-dev-1234").shouldBe(true)
    }

    @Test
    fun `the Kotlin releases are looked up in Maven Central`() {
        regex.matches("2.5.0").shouldBe(false)
        regex.matches("2.5.0-Beta1").shouldBe(false)
        regex.matches("2.5.0-RC2").shouldBe(false)
    }
}
