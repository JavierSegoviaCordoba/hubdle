package com.kotlin.multiplatform

import kotlin.test.Test
import kotlin.test.assertEquals

class KotlinJvmAndAndroidTest {

    @Test
    fun greeting() {
        assertEquals("Hello JVM and Android", KotlinJvmAndAndroid.greeting)
    }
}
