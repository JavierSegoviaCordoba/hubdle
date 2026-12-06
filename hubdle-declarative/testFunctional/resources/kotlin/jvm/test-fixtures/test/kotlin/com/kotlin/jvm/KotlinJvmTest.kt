package com.kotlin.jvm

import kotlin.test.Test
import kotlin.test.assertEquals

class KotlinJvmTest {

    @Test
    fun greeting() {
        assertEquals(KotlinJvm.greeting(), KotlinJvmFixture.greeting)
    }

    @Test
    fun functions() {
        assertEquals(listOf("greeting"), KotlinJvmFixture.functions)
    }
}
