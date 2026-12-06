package com.kotlin.multiplatform

import kotlin.test.Test
import kotlin.test.assertEquals

class KotlinJvmTest {

    @Test
    fun greeting() {
        assertEquals("Hello JVM", KotlinJvm.greeting)
    }
}
