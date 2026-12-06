package com.kotlin.multiplatform

import kotlin.test.Test
import kotlin.test.assertEquals

class KotlinAndroidTest {

    @Test
    fun greeting() {
        assertEquals("Hello JVM and Android Android", KotlinAndroid.greeting)
    }
}
