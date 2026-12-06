package com.kotlin.jvm

import io.kotest.matchers.shouldBe
import kotlin.test.Test

class KotlinJvmFunctionalTest {

    @Test
    fun greeting() {
        KotlinJvm.greeting().shouldBe("Hello")
    }
}
