package com.kotlin.jvm

import io.kotest.matchers.shouldBe

object KotlinJvmFixture {

    fun assertGreeting(greeting: String) {
        greeting.shouldBe("Hello")
    }
}
