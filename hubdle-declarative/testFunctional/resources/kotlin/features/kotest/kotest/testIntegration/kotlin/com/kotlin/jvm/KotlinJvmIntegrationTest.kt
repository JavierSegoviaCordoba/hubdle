package com.kotlin.jvm

import io.kotest.matchers.shouldBe
import kotlin.test.Test

class KotlinJvmIntegrationTest {

    @Test
    fun greeting() {
        KotlinJvm.greeting().shouldBe("Hello")
    }
}
