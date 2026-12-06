package com.kotlin.multiplatform

import kotlin.test.Test
import kotlin.test.assertEquals

class KotlinJsTest {

    @Test
    fun greeting() {
        assertEquals("Hello JS", KotlinJs.greeting)
    }
}
