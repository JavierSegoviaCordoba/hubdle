package com.kotlin.jvm

import io.kotest.matchers.shouldBe
import kotlin.test.Test

class KotlinJvmTest {

    @Test
    fun greeting() {
        KotlinJvm.greeting().shouldBe("Hello")
    }
}
