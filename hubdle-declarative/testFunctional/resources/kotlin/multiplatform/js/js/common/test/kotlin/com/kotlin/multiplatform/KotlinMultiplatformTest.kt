package com.kotlin.multiplatform

import kotlin.test.Test
import kotlin.test.assertEquals

class KotlinMultiplatformTest {

    @Test
    fun greeting() {
        assertEquals("Hello", KotlinMultiplatform.GREETING)
    }
}
