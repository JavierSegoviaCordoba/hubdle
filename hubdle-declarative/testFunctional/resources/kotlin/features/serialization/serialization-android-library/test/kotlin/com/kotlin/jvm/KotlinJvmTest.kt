package com.kotlin.jvm

import kotlin.test.Test
import kotlin.test.assertEquals

class KotlinJvmTest {

    @Test
    fun greeting() {
        assertEquals("""{"message":"Hello"}""", KotlinJvm.greeting())
    }
}
