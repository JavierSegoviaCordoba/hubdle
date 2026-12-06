package com.kotlin.jvm

import com.javiersc.kotlin.test.assertEquals
import kotlin.test.Test

class KotlinJvmTest {

    @Test
    fun greeting() {
        KotlinJvm.hasGreeting("Hello").assertEquals(true)
    }
}
