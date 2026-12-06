package com.kotlin.jvm

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class KotlinJvmTest {

    @Test
    fun konfig() {
        assertEquals("Hello", KotlinJvmKonfig.greeting)
        assertEquals(42, KotlinJvmKonfig.answer)
        assertTrue(KotlinJvmKonfig.enabled)
    }
}
