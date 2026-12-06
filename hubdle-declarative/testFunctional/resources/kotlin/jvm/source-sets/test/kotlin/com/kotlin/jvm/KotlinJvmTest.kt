package com.kotlin.jvm

import kotlin.test.Test
import kotlin.test.assertEquals

class KotlinJvmTest {

    @Test
    fun greeting() {
        assertEquals("Hello", JavaJvm.greeting())
    }

    @Test
    fun resources() {
        assertEquals("main", resource("/main.txt"))
        assertEquals("test", resource("/test.txt"))
    }

    private fun resource(name: String): String =
        checkNotNull(this::class.java.getResource(name)).readText().trim()
}
